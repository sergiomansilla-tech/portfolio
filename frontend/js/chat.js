(function (global) {
    "use strict";

    var doc = global.document;
    if (!doc) {
        return;
    }

    var MAX_MENSAJE = 800;
    var MAX_HISTORIAL = 8;
    var TIMEOUT_MS = 60000;
    var BIENVENIDA = "Hola, soy el asistente del portfolio de Sergio Mansilla. " +
        "Puedo contarte sobre su perfil, formación, proyectos y experiencia, según la información publicada en este sitio. " +
        "¿Qué te gustaría saber?";
    var SUGERENCIAS = [
        "¿Quién es Sergio Mansilla?",
        "¿Qué experiencia laboral tiene?",
        "¿Qué conocimientos tiene en Java?",
        "¿Qué diferencia hay entre Kiosco y ERP?",
        "¿Dónde puedo ver su código?"
    ];

    var config = global.PORTFOLIO_CONFIG || {};
    var configuredBase = String(config.apiBase || "").trim().replace(/\/$/, "");
    var path = global.location && global.location.pathname ? global.location.pathname : "/";
    var apiBase = configuredBase || path.substring(0, path.lastIndexOf("/"));

    var historial = [];
    var sesionId = null;
    var enEspera = false;
    var el = {};

    function crear(tag, className, text) {
        var node = doc.createElement(tag);
        if (className) {
            node.className = className;
        }
        if (text) {
            node.textContent = text;
        }
        return node;
    }

    /** Inserta texto plano y convierte unicamente URLs https en enlaces seguros. */
    function escribirTexto(node, texto) {
        var regex = /(https:\/\/[^\s<>"')]+)/g;
        var ultimo = 0;
        var match;
        while ((match = regex.exec(texto)) !== null) {
            if (match.index > ultimo) {
                node.appendChild(doc.createTextNode(texto.slice(ultimo, match.index)));
            }
            var a = doc.createElement("a");
            a.href = match[1];
            a.textContent = match[1];
            a.target = "_blank";
            a.rel = "noopener noreferrer";
            node.appendChild(a);
            ultimo = match.index + match[1].length;
        }
        if (ultimo < texto.length) {
            node.appendChild(doc.createTextNode(texto.slice(ultimo)));
        }
    }

    function agregarMensaje(tipo, texto, simulado) {
        var node = crear("div", "chat-msg chat-msg-" + tipo);
        if (simulado) {
            node.appendChild(crear("span", "chat-sim-badge", "Modo simulado local (sin Grok)"));
        }
        escribirTexto(node, texto);
        el.log.appendChild(node);
        bajar();
        return node;
    }

    function bajar() {
        el.log.scrollTop = el.log.scrollHeight;
    }

    function mostrarEscribiendo() {
        var node = crear("div", "chat-msg chat-msg-bot");
        node.id = "chat-typing";
        node.setAttribute("aria-label", "El asistente está escribiendo");
        var dots = crear("span", "chat-typing");
        dots.appendChild(crear("i"));
        dots.appendChild(crear("i"));
        dots.appendChild(crear("i"));
        node.appendChild(dots);
        el.log.appendChild(node);
        bajar();
    }

    function ocultarEscribiendo() {
        var node = doc.getElementById("chat-typing");
        if (node) {
            node.remove();
        }
    }

    function setEspera(valor) {
        enEspera = valor;
        el.send.disabled = valor;
        el.input.disabled = valor;
        el.panel.setAttribute("aria-busy", String(valor));
        if (!valor) {
            el.input.focus();
        }
    }

    function reiniciar(bienvenida) {
        historial = [];
        sesionId = null;
        el.log.textContent = "";
        agregarMensaje("bot", bienvenida);
        el.suggestions.hidden = false;
        el.input.value = "";
        actualizarContador();
    }

    function actualizarContador() {
        el.counter.textContent = el.input.value.length + "/" + MAX_MENSAJE;
    }

    function enviar(textoEntrada) {
        var texto = String(textoEntrada || "").trim();
        if (!texto || enEspera) {
            return;
        }
        if (texto.length > MAX_MENSAJE) {
            agregarMensaje("error", "El mensaje supera los " + MAX_MENSAJE + " caracteres.");
            return;
        }

        agregarMensaje("user", texto);
        el.suggestions.hidden = true;
        el.input.value = "";
        actualizarContador();
        setEspera(true);
        mostrarEscribiendo();

        var controller = typeof AbortController === "function" ? new AbortController() : null;
        var timer = controller ? global.setTimeout(function () { controller.abort(); }, TIMEOUT_MS) : null;

        global.fetch(apiBase + "/api/agente/chat", {
            method: "POST",
            headers: { "Content-Type": "application/json", "Accept": "application/json" },
            body: JSON.stringify({
                mensaje: texto,
                sesionId: sesionId,
                historial: historial.slice(-MAX_HISTORIAL)
            }),
            signal: controller ? controller.signal : undefined
        }).then(function (response) {
            return response.text().then(function (raw) {
                var body = null;
                try { body = raw ? JSON.parse(raw) : null; } catch (e) { body = null; }
                if (!response.ok || !body || body.ok !== true || !body.data) {
                    var mensaje = body && body.error ? body.error : "El asistente no está disponible en este momento.";
                    throw new Error(mensaje);
                }
                return body.data;
            });
        }).then(function (data) {
            ocultarEscribiendo();
            sesionId = data.sesionId || sesionId;
            historial.push({ rol: "user", contenido: texto });
            historial.push({ rol: "assistant", contenido: data.respuesta });
            agregarMensaje("bot", data.respuesta, data.simulado === true);
        }).catch(function (error) {
            ocultarEscribiendo();
            var msg = error && error.name === "AbortError"
                ? "La respuesta tardó demasiado. Intentá nuevamente."
                : (error instanceof TypeError ? "No se pudo conectar con el servidor. Revisá tu conexión." : error.message);
            agregarMensaje("error", msg);
        }).then(function () {
            if (timer) {
                global.clearTimeout(timer);
            }
            setEspera(false);
        });
    }

    function abrir() {
        el.panel.hidden = false;
        el.fab.setAttribute("aria-expanded", "true");
        el.fab.setAttribute("aria-label", "Cerrar asistente");
        el.input.focus();
    }

    function cerrar() {
        el.panel.hidden = true;
        el.fab.setAttribute("aria-expanded", "false");
        el.fab.setAttribute("aria-label", "Abrir asistente");
        el.fab.focus();
    }

    function construir(bienvenida) {
        el.fab = crear("button", "chat-fab");
        el.fab.type = "button";
        el.fab.id = "chat-fab";
        el.fab.setAttribute("aria-label", "Abrir asistente");
        el.fab.setAttribute("aria-expanded", "false");
        el.fab.setAttribute("aria-controls", "chat-panel");
        el.fab.innerHTML = "<i class=\"fas fa-comments\" aria-hidden=\"true\"></i>";

        el.panel = crear("section", "chat-panel");
        el.panel.id = "chat-panel";
        el.panel.hidden = true;
        el.panel.setAttribute("role", "dialog");
        el.panel.setAttribute("aria-label", "Asistente del portfolio");

        var header = crear("div", "chat-header");
        var title = crear("div", "chat-title");
        title.appendChild(crear("strong", "", "Asistente del portfolio"));
        title.appendChild(crear("span", "", "Responde con información publicada en este sitio"));
        var nuevo = crear("button", "chat-icon-btn");
        nuevo.type = "button";
        nuevo.title = "Nueva conversación";
        nuevo.setAttribute("aria-label", "Iniciar una conversación nueva");
        nuevo.innerHTML = "<i class=\"fas fa-rotate-right\" aria-hidden=\"true\"></i>";
        var cerrarBtn = crear("button", "chat-icon-btn");
        cerrarBtn.type = "button";
        cerrarBtn.title = "Cerrar";
        cerrarBtn.setAttribute("aria-label", "Cerrar el asistente");
        cerrarBtn.innerHTML = "<i class=\"fas fa-xmark\" aria-hidden=\"true\"></i>";
        header.appendChild(title);
        header.appendChild(nuevo);
        header.appendChild(cerrarBtn);

        el.log = crear("div", "chat-log");
        el.log.setAttribute("role", "log");
        el.log.setAttribute("aria-live", "polite");
        el.log.tabIndex = 0;

        el.suggestions = crear("div", "chat-suggestions");
        SUGERENCIAS.forEach(function (pregunta) {
            var chip = crear("button", "chat-chip", pregunta);
            chip.type = "button";
            chip.addEventListener("click", function () { enviar(pregunta); });
            el.suggestions.appendChild(chip);
        });

        var form = crear("form", "chat-form");
        el.input = crear("textarea", "chat-input");
        el.input.rows = 1;
        el.input.maxLength = MAX_MENSAJE;
        el.input.placeholder = "Escribí tu pregunta...";
        el.input.setAttribute("aria-label", "Mensaje para el asistente");
        el.send = crear("button", "chat-send");
        el.send.type = "submit";
        el.send.setAttribute("aria-label", "Enviar mensaje");
        el.send.innerHTML = "<i class=\"fas fa-paper-plane\" aria-hidden=\"true\"></i>";
        form.appendChild(el.input);
        form.appendChild(el.send);

        el.counter = crear("div", "chat-counter");

        el.panel.appendChild(header);
        el.panel.appendChild(el.log);
        el.panel.appendChild(el.suggestions);
        el.panel.appendChild(form);
        el.panel.appendChild(el.counter);
        doc.body.appendChild(el.panel);
        doc.body.appendChild(el.fab);

        el.fab.addEventListener("click", function () { if (el.panel.hidden) { abrir(); } else { cerrar(); } });
        cerrarBtn.addEventListener("click", cerrar);
        nuevo.addEventListener("click", function () { if (!enEspera) { reiniciar(bienvenida); } });
        form.addEventListener("submit", function (event) {
            event.preventDefault();
            enviar(el.input.value);
        });
        el.input.addEventListener("keydown", function (event) {
            if (event.key === "Enter" && !event.shiftKey) {
                event.preventDefault();
                enviar(el.input.value);
            }
        });
        el.input.addEventListener("keypress", function (event) {
            if (event.key === "Enter" && !event.shiftKey) {
                event.preventDefault();
            }
        });
        el.input.addEventListener("input", actualizarContador);
        el.panel.addEventListener("keydown", function (event) {
            if (event.key === "Escape") {
                cerrar();
            }
        });

        reiniciar(bienvenida);
    }

    function iniciar() {
        var bienvenida = BIENVENIDA;
        var controller = typeof AbortController === "function" ? new AbortController() : null;
        var timer = controller ? global.setTimeout(function () { controller.abort(); }, 8000) : null;
        global.fetch(apiBase + "/api/configuracion/agente", {
            headers: { "Accept": "application/json" },
            cache: "no-store",
            signal: controller ? controller.signal : undefined
        }).then(function (response) {
            return response.ok ? response.json() : null;
        }).then(function (body) {
            var publico = body && body.ok && body.data && body.data.publico ? body.data.publico : {};
            if (publico.activo === false) {
                return false;
            }
            if (typeof publico.mensajeBienvenida === "string" && publico.mensajeBienvenida.trim()) {
                bienvenida = publico.mensajeBienvenida.trim();
            }
            return true;
        }).catch(function () {
            return true;
        }).then(function (montar) {
            if (timer) {
                global.clearTimeout(timer);
            }
            if (montar) {
                construir(bienvenida);
            }
        });
    }

    if (doc.readyState === "loading") {
        doc.addEventListener("DOMContentLoaded", iniciar);
    } else {
        iniciar();
    }
})(window);
