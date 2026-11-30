/** Utilitarios de interface. Nada aqui usa innerHTML com dados do usuario (evita XSS). */
(function (global) {
  "use strict";

  const RARIDADES = {
    COMUM: "Comum", INCOMUM: "Incomum", RARO: "Raro", EPICO: "Épico", LENDARIO: "Lendário"
  };

  const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

  /** el("td", {class:"x"}, "texto" | Node | [..]) */
  function el(tag, attrs, filhos) {
    const e = document.createElement(tag);
    Object.entries(attrs || {}).forEach(([k, v]) => {
      if (v === null || v === undefined || v === false) return;
      if (k === "class") e.className = v;
      else if (k.startsWith("on") && typeof v === "function") e.addEventListener(k.slice(2), v);
      else e.setAttribute(k, v === true ? "" : v);
    });
    [].concat(filhos === undefined ? [] : filhos).forEach(f => {
      if (f === null || f === undefined) return;
      e.append(f instanceof Node ? f : document.createTextNode(String(f)));
    });
    return e;
  }

  /** Mostra um alerta dentro de "container". Sucesso some sozinho; erro fica ate ser fechado. */
  function alerta(container, tipo, mensagem) {
    const fechar = el("button", { type: "button", "aria-label": "Fechar", onclick: () => caixa.remove() }, "×");
    const caixa = el("div", { class: "alert " + tipo, role: tipo === "error" ? "alert" : "status" },
      [el("span", {}, mensagem), fechar]);
    container.replaceChildren(caixa);
    if (tipo === "success") setTimeout(() => caixa.remove(), 4000);
  }

  function limparAlertas(container) { container.replaceChildren(); }

  function mostrarErrosCampos(form, campos) {
    limparErrosCampos(form);
    Object.entries(campos || {}).forEach(([chave, msg]) => {
      const nome = chave.split(".")[0]; // "categoria.id" -> "categoria"
      const alvo = form.querySelector('[data-error-for="' + nome + '"]');
      const input = form.elements[nome];
      if (alvo && !alvo.textContent) alvo.textContent = msg;
      if (input && input.classList) input.classList.add("invalid");
    });
  }

  function limparErrosCampos(form) {
    form.querySelectorAll(".error").forEach(s => { s.textContent = ""; });
    form.querySelectorAll(".invalid").forEach(i => i.classList.remove("invalid"));
  }

  function badgeRaridade(raridade) {
    return el("span", { class: "badge " + String(raridade).toLowerCase() }, RARIDADES[raridade] || raridade);
  }

  global.UI = { RARIDADES, moeda, el, alerta, limparAlertas, mostrarErrosCampos, limparErrosCampos, badgeRaridade };
})(window);
