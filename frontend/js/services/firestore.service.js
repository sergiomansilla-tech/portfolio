(function (global) {
    const config = global.PORTFOLIO_CONFIG || {};
    const configuredBase = String(config.apiBase || "").trim().replace(/\/$/, "");
    const path = global.location && global.location.pathname ? global.location.pathname : "/";
    const detectedBase = path.substring(0, path.lastIndexOf("/"));
    const apiBase = configuredBase || detectedBase;

    function request(resource) {
        return fetch(apiBase + resource, {
            headers: { "Accept": "application/json" },
            cache: "no-store"
        }).then(function (response) {
            return response.text().then(function (raw) {
                let body = null;
                try {
                    body = raw ? JSON.parse(raw) : null;
                } catch (error) {
                    body = null;
                }

                if (!response.ok) {
                    const error = new Error((body && body.error) || "HTTP_" + response.status);
                    error.status = response.status;
                    throw error;
                }

                if (!body || body.ok !== true) {
                    const error = new Error("Respuesta inválida del servidor");
                    error.status = response.status;
                    throw error;
                }

                return body.data;
            });
        });
    }

    global.PortfolioFirestoreService = Object.freeze({
        getPerfil: function () {
            return request("/api/perfil");
        },
        getProyectos: function () {
            return request("/api/proyectos");
        },
        getExperiencias: function () {
            return request("/api/experiencias");
        },
        getFormacion: function () {
            return request("/api/formacion");
        },
        getConocimientos: function () {
            return request("/api/conocimientos");
        },
        getConfiguracionAgente: function () {
            return request("/api/configuracion/agente");
        },
        getPreguntasFrecuentes: function () {
            return request("/api/preguntas-frecuentes");
        }
    });
})(window);
