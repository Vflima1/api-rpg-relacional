/**
 * Camada de acesso a API (a GUI conversa com o backend SOMENTE por HTTP).
 * Para apontar para outro endereco, defina antes deste script:
 *   <script>window.API_BASE_URL = "http://meu-servidor:8080/api";</script>
 */
(function (global) {
  "use strict";

const API_BASE = (global.API_BASE_URL || "http://localhost:8081/api").replace(/\/+$/, "");
  const TIMEOUT_MS = 10000;

  class ApiError extends Error {
    constructor(message, { status = 0, campos = null, rede = false } = {}) {
      super(message);
      this.name = "ApiError";
      this.status = status;
      this.campos = campos; // { campo: mensagem } vindo do 400 de validacao
      this.rede = rede;     // true = nao conseguiu falar com a API
    }
  }

  const MENSAGENS_PADRAO = {
    400: "Dados inválidos. Verifique o formulário.",
    404: "Registro não encontrado (talvez já tenha sido removido).",
    409: "Operação em conflito com os dados existentes.",
    500: "Erro interno no servidor. Tente novamente mais tarde."
  };

  async function request(path, { method = "GET", body } = {}) {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);
    const headers = { Accept: "application/json" };
    if (body !== undefined) headers["Content-Type"] = "application/json";

    let response;
    try {
      response = await fetch(API_BASE + path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
        signal: controller.signal
      });
    } catch (e) {
      const msg = e && e.name === "AbortError"
        ? "A API demorou demais para responder. Tente novamente."
        : "Não foi possível conectar à API (" + API_BASE + "). Verifique se o backend está em execução.";
      throw new ApiError(msg, { status: 0, rede: true });
    } finally {
      clearTimeout(timer);
    }

    if (response.status === 204) return null;

    let dados = null;
    try {
      const texto = await response.text();
      if (texto) dados = JSON.parse(texto);
    } catch (_) { /* corpo nao-JSON: usa mensagem padrao */ }

    if (!response.ok) {
      const msg = (dados && (dados.mensagem || dados.detail || dados.message))
        || MENSAGENS_PADRAO[response.status]
        || "Erro inesperado (HTTP " + response.status + ").";
      throw new ApiError(msg, { status: response.status, campos: dados && dados.campos ? dados.campos : null });
    }
    return dados;
  }

  const Api = {
    base: API_BASE,
    // Itens
    listarItens: (nome) => request("/itens" + (nome ? "?nome=" + encodeURIComponent(nome) : "")),
    criarItem: (item) => request("/itens", { method: "POST", body: item }),
    atualizarItem: (id, item) => request("/itens/" + id, { method: "PUT", body: item }),
    removerItem: (id) => request("/itens/" + id, { method: "DELETE" }),
    // Categorias
    listarCategorias: () => request("/categorias"),
    criarCategoria: (nome) => request("/categorias", { method: "POST", body: { nome } }),
    removerCategoria: (id) => request("/categorias/" + id, { method: "DELETE" })
  };

  global.Api = Api;
  global.ApiError = ApiError;
})(typeof window !== "undefined" ? window : globalThis);
