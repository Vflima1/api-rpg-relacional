/** Controlador da GUI: liga os formularios/tabelas as chamadas da API. */
(function () {
  "use strict";
  const { el, alerta, limparAlertas, mostrarErrosCampos, limparErrosCampos, badgeRaridade, moeda } = UI;

  const $ = (id) => document.getElementById(id);
  const alertaGlobal = $("alert-area");
  const alertaForm = $("form-alert");
  const dialog = $("dialog-item");
  const formItem = $("form-item");
  const formCategoria = $("form-categoria");
  const selCategoria = $("f-categoria");

  const estado = { categorias: [], editandoId: null, seqItens: 0, salvando: false };

  // ======================= util =======================
  function statusApi(online) {
    const s = $("api-status");
    s.textContent = online ? "API online" : "API offline";
    s.className = "api-status " + (online ? "online" : "offline");
  }

  function tratarErro(e, container) {
    if (e instanceof ApiError) {
      if (e.rede) statusApi(false);
      alerta(container || alertaGlobal, "error", e.message);
    } else {
      console.error(e);
      alerta(container || alertaGlobal, "error",
        "Erro inesperado na interface: " + (e && e.message ? e.message : String(e)));
    }
  }

  function linhaEstado(tbody, colunas, conteudo) {
    tbody.replaceChildren(el("tr", {}, el("td", { class: "estado", colspan: colunas }, conteudo)));
  }

  // ======================= categorias =======================
  async function carregarCategorias() {
    try {
      estado.categorias = await Api.listarCategorias();
      statusApi(true);
      renderSelectCategorias();
      renderTabelaCategorias();
      return true;
    } catch (e) {
      console.error("Falha ao carregar categorias:", e);
      tratarErro(e);
      selCategoria.replaceChildren(el("option", { value: "" }, "Falha ao carregar categorias"));
      linhaEstado($("tbody-categorias"), 3, [
        "Não foi possível carregar as categorias. ",
        el("button", { class: "btn small", type: "button", onclick: carregarCategorias }, "Tentar novamente")
      ]);
      return false;
    }
  }

  function renderSelectCategorias(selecionada) {
    const atual = selecionada !== undefined ? String(selecionada) : selCategoria.value;
    selCategoria.replaceChildren(
      el("option", { value: "" }, estado.categorias.length ? "Selecione…" : "Nenhuma categoria cadastrada"),
      ...estado.categorias.map(c => el("option", { value: c.id }, c.nome))
    );
    selCategoria.value = atual;
  }

  function renderTabelaCategorias() {
    const tbody = $("tbody-categorias");
    if (!estado.categorias.length) return linhaEstado(tbody, 3, "Nenhuma categoria cadastrada.");
    tbody.replaceChildren(...estado.categorias.map(c => el("tr", {}, [
      el("td", {}, c.id),
      el("td", {}, c.nome),
      el("td", { class: "acoes" }, el("button", {
        class: "btn small danger", type: "button", onclick: (ev) => excluirCategoria(c, ev.currentTarget)
      }, "Excluir"))
    ])));
  }

  formCategoria.addEventListener("submit", async (ev) => {
    ev.preventDefault();
    limparErrosCampos(formCategoria);
    const nome = $("cat-nome").value.trim();
    const erros = {};
    if (!nome) erros.nome = "O nome da categoria é obrigatório";
    else if (nome.length < 2 || nome.length > 50) erros.nome = "O nome da categoria deve ter entre 2 e 50 caracteres";
    if (Object.keys(erros).length) return mostrarErrosCampos(formCategoria, erros);

    const botao = $("btn-add-categoria");
    botao.disabled = true;
    try {
      await Api.criarCategoria(nome);
      formCategoria.reset();
      alerta(alertaGlobal, "success", "Categoria \"" + nome + "\" criada.");
      await carregarCategorias();
    } catch (e) {
      if (e instanceof ApiError && e.campos) mostrarErrosCampos(formCategoria, e.campos);
      tratarErro(e);
    } finally {
      botao.disabled = false;
    }
  });

  async function excluirCategoria(cat, botao) {
    if (!confirm("Excluir a categoria \"" + cat.nome + "\"?")) return;
    botao.disabled = true;
    try {
      await Api.removerCategoria(cat.id);
      alerta(alertaGlobal, "success", "Categoria \"" + cat.nome + "\" excluída.");
    } catch (e) {
      tratarErro(e); // 409 (categoria com itens) aparece aqui, em linguagem amigavel
    } finally {
      botao.disabled = false;
      await carregarCategorias();
    }
  }

  // ======================= itens =======================
  async function carregarItens() {
    const seq = ++estado.seqItens; // ignora respostas antigas (busca rapida)
    const tbody = $("tbody-itens");
    linhaEstado(tbody, 7, "Carregando…");
    try {
      const itens = await Api.listarItens($("busca").value.trim());
      if (seq !== estado.seqItens) return;
      statusApi(true);
      renderTabelaItens(itens);
    } catch (e) {
      if (seq !== estado.seqItens) return;
      tratarErro(e);
      linhaEstado(tbody, 7, [
        "Não foi possível carregar os itens. ",
        el("button", { class: "btn small", type: "button", onclick: carregarItens }, "Tentar novamente")
      ]);
    }
  }

  function renderTabelaItens(itens) {
    const tbody = $("tbody-itens");
    if (!itens.length) {
      return linhaEstado(tbody, 7, $("busca").value.trim()
        ? "Nenhum item encontrado para essa busca."
        : "Nenhum item cadastrado. Clique em \"+ Novo item\".");
    }
    tbody.replaceChildren(...itens.map(i => el("tr", {}, [
      el("td", {}, i.id),
      el("td", {}, i.nome),
      el("td", {}, badgeRaridade(i.raridade)),
      el("td", { class: "num" }, moeda.format(i.preco)),
      el("td", { class: "num" }, i.nivelMinimo),
      el("td", {}, el("span", { class: "chip" }, i.categoria ? i.categoria.nome : "—")),
      el("td", { class: "acoes" }, [
        el("button", { class: "btn small", type: "button", onclick: () => abrirFormulario(i) }, "Editar"),
        el("button", { class: "btn small danger", type: "button",
          onclick: (ev) => excluirItem(i, ev.currentTarget) }, "Excluir")
      ])
    ])));
  }

  async function excluirItem(item, botao) {
    if (!confirm("Excluir o item \"" + item.nome + "\"?")) return;
    botao.disabled = true;
    try {
      await Api.removerItem(item.id);
      alerta(alertaGlobal, "success", "Item \"" + item.nome + "\" excluído.");
    } catch (e) {
      tratarErro(e);
    } finally {
      await carregarItens();
    }
  }

  // ---------- formulario (cadastro / edicao) ----------
  async function abrirFormulario(item) {
    estado.editandoId = item ? item.id : null;
    $("dialog-titulo").textContent = item ? "Editar item #" + item.id : "Novo item";
    formItem.reset();
    limparErrosCampos(formItem);
    limparAlertas(alertaForm);

    // Se a lista de categorias falhou antes, tenta de novo para o <select> funcionar
    if (!estado.categorias.length) {
      const ok = await carregarCategorias();
      if (!ok) alerta(alertaForm, "error", "Não foi possível carregar as categorias. Verifique se a API está rodando e tente novamente.");
    }
    if (estado.categorias.length) renderSelectCategorias("");

    if (item) {
      $("f-nome").value = item.nome;
      $("f-raridade").value = item.raridade;
      $("f-preco").value = item.preco;
      $("f-nivel").value = item.nivelMinimo;
      selCategoria.value = item.categoria ? String(item.categoria.id) : "";
    }
    if (!dialog.open) dialog.showModal();
    $("f-nome").focus();
  }

  function lerFormulario() {
    const nivel = $("f-nivel").value.trim();
    return {
      nome: $("f-nome").value.trim(),
      raridade: $("f-raridade").value,
      precoTexto: $("f-preco").value.trim(),
      nivelTexto: nivel,
      categoriaId: selCategoria.value
    };
  }

  /** Mesmas regras do backend, para dar retorno imediato (o backend continua sendo a autoridade). */
  function validarItem(v) {
    const erros = {};
    if (!v.nome) erros.nome = "O nome é obrigatório";
    else if (v.nome.length < 2 || v.nome.length > 100) erros.nome = "O nome deve ter entre 2 e 100 caracteres";

    if (!v.raridade) erros.raridade = "A raridade é obrigatória";

    if (v.precoTexto === "") erros.preco = "O preço é obrigatório";
    else if (Number(v.precoTexto) < 0) erros.preco = "O preço não pode ser negativo";
    else if (!/^\d{1,10}(\.\d{1,2})?$/.test(v.precoTexto)) erros.preco = "O preço deve ter no máximo 10 inteiros e 2 decimais";

    if (v.nivelTexto !== "") {
      const n = Number(v.nivelTexto);
      if (!Number.isInteger(n) || n < 1) erros.nivelMinimo = "O nível mínimo deve ser no mínimo 1";
      else if (n > 100) erros.nivelMinimo = "O nível mínimo deve ser no máximo 100";
    }

    if (!v.categoriaId) erros.categoria = "A categoria é obrigatória";
    return erros;
  }

  formItem.addEventListener("submit", async (ev) => {
    ev.preventDefault();
    if (estado.salvando) return; // evita duplo clique / item duplicado
    limparErrosCampos(formItem);
    limparAlertas(alertaForm);

    const v = lerFormulario();
    const erros = validarItem(v);
    if (Object.keys(erros).length) {
      mostrarErrosCampos(formItem, erros);
      alerta(alertaForm, "error", "Corrija os campos destacados antes de salvar.");
      return;
    }

    const payload = {
      nome: v.nome,
      raridade: v.raridade,
      preco: Number(v.precoTexto),
      nivelMinimo: v.nivelTexto === "" ? null : Number(v.nivelTexto),
      categoria: { id: Number(v.categoriaId) }
    };

    const botao = $("btn-salvar");
    estado.salvando = true;
    botao.disabled = true;
    botao.textContent = "Salvando…";
    try {
      const editando = estado.editandoId !== null;
      if (editando) await Api.atualizarItem(estado.editandoId, payload);
      else await Api.criarItem(payload);
      dialog.close();
      alerta(alertaGlobal, "success", "Item \"" + payload.nome + "\" " + (editando ? "atualizado." : "cadastrado."));
      await carregarItens();
    } catch (e) {
      // Erros do backend (400 com "campos", 404, 409, rede...) aparecem DENTRO do formulario
      if (e instanceof ApiError && e.campos) mostrarErrosCampos(formItem, e.campos);
      tratarErro(e, alertaForm);
    } finally {
      estado.salvando = false;
      botao.disabled = false;
      botao.textContent = "Salvar";
    }
  });

  $("btn-cancelar").addEventListener("click", () => dialog.close());
  $("btn-novo-item").addEventListener("click", () => abrirFormulario(null));

  // busca com debounce
  let timerBusca;
  $("busca").addEventListener("input", () => {
    clearTimeout(timerBusca);
    timerBusca = setTimeout(carregarItens, 300);
  });

  // ======================= abas =======================
  document.querySelectorAll(".tab").forEach(btn => btn.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach(b => {
      const ativo = b === btn;
      b.classList.toggle("active", ativo);
      b.setAttribute("aria-selected", String(ativo));
      $("tab-" + b.dataset.tab).hidden = !ativo;
    });
    limparAlertas(alertaGlobal);
  }));

  // ======================= inicializacao =======================
  (async function iniciar() {
    await carregarCategorias();
    await carregarItens();
  })();
})();
