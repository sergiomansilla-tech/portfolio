(function (global) {
    const service = global.PortfolioFirestoreService;
    const doc = global.document;

    function text(value) {
        return typeof value === "string" ? value.trim() : "";
    }

    function safeHttpUrl(value) {
        const clean = text(value);
        if (!clean || /[\u0000-\u001F\u007F]/.test(clean)) {
            return "";
        }
        return /^https?:\/\/[^/\s?#]+(?:[/?#][^\s]*)?$/i.test(clean) ? clean : "";
    }

    function escapeHtml(value) {
        return text(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function values(list) {
        if (!Array.isArray(list)) {
            return [];
        }
        return list.map(text).filter(Boolean);
    }

    function paragraph(tag, className, value) {
        const content = text(value);
        return content ? "<" + tag + (className ? " class=\"" + className + "\"" : "") + ">" + escapeHtml(content) + "</" + tag + ">" : "";
    }

    function chips(className, list) {
        return values(list)
            .map((value) => "<span class=\"" + className + "\">" + escapeHtml(value) + "</span>")
            .join("");
    }

    function state(id, kind, message) {
        const element = doc.getElementById(id);
        if (!element) {
            return;
        }
        element.hidden = false;
        element.className = "data-state data-" + kind;
        element.textContent = message;
    }

    function clearState(id) {
        const element = doc.getElementById(id);
        if (element) {
            element.hidden = true;
            element.textContent = "";
        }
    }

    function dateRange(start, end) {
        const from = start && start.seconds ? new Date(start.seconds * 1000).getFullYear() : "";
        const to = end && end.seconds ? new Date(end.seconds * 1000).getFullYear() : "";
        if (from && to) {
            return from + " - " + to;
        }
        return from || to || "";
    }

    function renderPerfil(perfil) {
        if (!perfil || typeof perfil !== "object") {
            return;
        }

        const brand = doc.querySelector(".brand-text");
        const fullName = [perfil.nombre, perfil.apellido].map(text).filter(Boolean).join(" ");
        if (brand && fullName) {
            brand.textContent = fullName;
        }

        const eyebrow = doc.getElementById("hero-eyebrow");
        if (eyebrow && text(perfil.tituloProfesional)) {
            eyebrow.textContent = text(perfil.tituloProfesional);
        }

        const targets = [
            ["hero-titulo", perfil.presentacion],
            ["hero-subtitle", perfil.sobreMi],
            ["hero-especialidad", perfil.especialidad],
            ["hero-perfil", perfil.objetivoProfesional],
            ["about-sobre-mi", perfil.sobreMi],
            ["contact-email", perfil.email]
        ];

        targets.forEach(([id, value]) => {
            const element = doc.getElementById(id);
            if (element && text(value)) {
                element.textContent = text(value);
            }
        });

        const emailElement = doc.getElementById("contact-email");
        const email = text(perfil.email);
        if (emailElement && email) {
            const link = emailElement.closest("a");
            if (link) {
                link.href = "mailto:" + encodeURIComponent(email) + "?subject=Contacto%20desde%20tu%20portfolio";
            }
        }

        const githubElement = doc.getElementById("contact-github");
        const github = safeHttpUrl(perfil.github);
        if (githubElement && github) {
            githubElement.href = github;
            const textEl = githubElement.querySelector("p");
            if (textEl) {
                textEl.textContent = github.replace(/^https?:\/\//, "");
            }
        }

        const linkedinElement = doc.getElementById("contact-linkedin");
        const linkedin = safeHttpUrl(perfil.linkedin);
        if (linkedinElement && linkedin) {
            linkedinElement.href = linkedin;
            const textEl = linkedinElement.querySelector("p");
            if (textEl) {
                textEl.textContent = linkedin.replace(/^https?:\/\//, "");
            }
        }

        clearState("perfil-estado");
    }

    function renderProyectos(proyectos, targetId, stateId) {
        const target = doc.getElementById(targetId);
        if (!target) {
            return;
        }

        const visible = Array.isArray(proyectos)
            ? proyectos.filter((proyecto) => proyecto && text(proyecto.nombre))
            : [];

        if (!visible.length) {
            state(stateId, "empty", "No hay proyectos con nombre cargados en Firestore; se conservan los casos publicados.");
            return;
        }

        clearState(stateId);
        target.innerHTML = visible.map((proyecto) => {
            const tag = text(proyecto.categoria) || "Proyecto";
            const problem = paragraph("p", "case-problem", proyecto.descripcionCorta || proyecto.problema);
            const desc = paragraph("p", "project-description", proyecto.solucion || proyecto.descripcion);
            const tech = values(proyecto.tecnologias).length
                ? "<div class=\"project-tech\">" + chips("tech-tag", proyecto.tecnologias) + "</div>"
                : "";
            const badges = values(proyecto.funcionalidades).length
                ? "<div class=\"inline-badges\">" + chips("", proyecto.funcionalidades) + "</div>"
                : "";

            const actions = [];
            if (proyecto.id === "sistema-kiosco" || text(proyecto.nombre).toLowerCase().includes("kiosco")) {
                actions.push("<a href=\"proyecto-kiosco.html\" class=\"button button-primary\">Ver caso</a>");
            }
            const githubUrl = safeHttpUrl(proyecto.githubUrl);
            if (githubUrl) {
                actions.push("<a href=\"" + escapeHtml(githubUrl) + "\" class=\"button button-secondary\" target=\"_blank\" rel=\"noopener noreferrer\">Ver código</a>");
            }

            const actionsHtml = actions.length
                ? "<div class=\"project-actions\">" + actions.join(" ") + "</div>"
                : "";

            return "<article class=\"project-card project-case reveal is-visible\">" +
                "<div class=\"case-head\"><span class=\"feature-project-tag\">" + escapeHtml(tag) + "</span>" +
                "<h2 class=\"project-title\">" + escapeHtml(proyecto.nombre) + "</h2></div>" +
                problem +
                desc +
                tech +
                badges +
                actionsHtml +
                "</article>";
        }).join("");
    }

    function renderConocimientos(conocimientos) {
        const target = doc.getElementById("skills-content");
        if (!target) {
            return;
        }

        const visible = Array.isArray(conocimientos)
            ? conocimientos.filter((item) => item && text(item.nombre))
            : [];

        if (!visible.length) {
            state("skills-estado", "empty", "Conocimientos sin cargar en Firestore; se conserva el stack publicado.");
            return;
        }

        clearState("skills-estado");
        target.innerHTML = visible.map((item) => {
            const cat = text(item.categoria) || text(item.tipo) || "Conocimiento";
            const desc = text(item.descripcion);
            return "<article class=\"skill-group reveal is-visible\">" +
                "<span class=\"feature-project-tag\">" + escapeHtml(cat) + "</span>" +
                "<h3>" + escapeHtml(item.nombre) + "</h3>" +
                (desc ? "<p class=\"skill-description\">" + escapeHtml(desc) + "</p>" : "") +
                "</article>";
        }).join("");
    }

    function renderExperiencia(experiencias) {
        const target = doc.getElementById("experiencia-content");
        if (!target) {
            return;
        }

        const list = Array.isArray(experiencias)
            ? experiencias
            : (experiencias && typeof experiencias === "object" ? [experiencias] : []);

        const visible = list.filter((experiencia) => {
            if (!experiencia || typeof experiencia !== "object") {
                return false;
            }
            if (text(experiencia.id).toLowerCase() === "ceramica-sp") {
                return false;
            }
            return [experiencia.empresa, experiencia.puesto, experiencia.descripcion,
                experiencia.actualmente].some(text) ||
                values(experiencia.responsabilidades).length ||
                values(experiencia.logros).length ||
                values(experiencia.tecnologias).length;
        });

        if (!visible.length) {
            target.innerHTML = "";
            state("experiencia-estado", "empty", "Sin experiencias publicadas en Firestore.");
            return;
        }

        clearState("experiencia-estado");
        target.innerHTML = visible.map((experiencia) => {
            const items = [
                ...values(experiencia.responsabilidades),
                ...values(experiencia.logros)
            ].map((value) => "<li>" + escapeHtml(value) + "</li>").join("");

            const range = dateRange(experiencia.fechaInicio, experiencia.fechaFin) || text(experiencia.actualmente);
            const url = safeHttpUrl(experiencia.url);
            const tech = values(experiencia.tecnologias).length
                ? "<div class=\"project-tech\">" + chips("tech-tag", experiencia.tecnologias) + "</div>"
                : "";
            const action = url
                ? "<div class=\"project-actions\"><a href=\"" + escapeHtml(url) + "\" class=\"button button-secondary\" target=\"_blank\" rel=\"noopener noreferrer\">Ver sistema publicado</a></div>"
                : "";

            return "<article class=\"timeline-card experience-card reveal is-visible\">" +
                "<span class=\"timeline-tag\">" + escapeHtml(text(experiencia.modalidad) || text(experiencia.tipo) || "Desarrollo de Software") + "</span>" +
                "<h3>" + escapeHtml(text(experiencia.puesto) || "Experiencia registrada") + "</h3>" +
                paragraph("p", "company-name", experiencia.empresa) +
                (range ? "<p class=\"data-date\">" + escapeHtml(range) + "</p>" : "") +
                paragraph("p", "experience-desc", experiencia.descripcion) +
                (items ? "<ul class=\"features-list\">" + items + "</ul>" : "") +
                tech +
                action +
                "</article>";
        }).join("");
    }

    function renderFormacion(formacion) {
        const target = doc.getElementById("education-content");
        if (!target || !formacion || typeof formacion !== "object") {
            return;
        }

        const hasData = [formacion.nombre, formacion.institucion, formacion.descripcion,
            formacion.estado].some(text) || values(formacion.conocimientos).length;

        if (!hasData) {
            state("education-estado", "empty", "Formación sin datos cargados en Firestore; se conserva el contenido previo.");
            return;
        }

        const range = formacion.actualmente === true
            ? "En curso"
            : dateRange(formacion.fechaInicio, formacion.fechaFin);

        clearState("education-estado");
        target.innerHTML = "<article class=\"timeline-card reveal is-visible\">" +
            "<span class=\"timeline-tag\">" + escapeHtml(text(formacion.estado) || "Formación") + "</span>" +
            "<h3>" + escapeHtml(text(formacion.nombre) || "Formación registrada") + "</h3>" +
            paragraph("p", "", formacion.institucion) +
            paragraph("p", "", formacion.descripcion) +
            (range ? "<p class=\"data-date\">" + escapeHtml(range) + "</p>" : "") +
            (values(formacion.conocimientos).length ? "<div class=\"inline-badges\">" + chips("", formacion.conocimientos) + "</div>" : "") +
            "</article>";
    }

    function renderPreguntas(preguntas) {
        const target = doc.getElementById("faq-content");
        const section = doc.getElementById("faq");
        const faqNavLink = doc.querySelector("a[href=\"#faq\"]");
        if (!target) {
            return;
        }

        const items = Array.isArray(preguntas) ? preguntas : [];
        if (faqNavLink && faqNavLink.parentElement) {
            faqNavLink.parentElement.hidden = !items.length;
        }
        if (!items.length) {
            if (section) {
                section.hidden = true;
            }
            clearState("faq-estado");
            return;
        }

        if (section) {
            section.hidden = false;
        }
        clearState("faq-estado");
        target.innerHTML = items.map((item) => {
            const content = Object.keys(item || {})
                .filter((key) => text(item[key]))
                .map((key) => "<p><strong>" + escapeHtml(key) + ":</strong> " + escapeHtml(item[key]) + "</p>")
                .join("");
            return "<article class=\"info-card reveal is-visible\">" + content + "</article>";
        }).join("");
    }

    function load(loader, onSuccess, stateId) {
        state(stateId, "loading", "Cargando información desde Firestore...");
        return loader().then(function (data) {
            onSuccess(data);
        }).catch(function (error) {
            if (error && error.status === 404) {
                state(stateId, "empty", "Sin información publicada para esta sección.");
                return;
            }
            state(stateId, "error", "No se pudo cargar la información. Intentá recargar la página.");
        });
    }

    function init(page) {
        if (!service || !doc) {
            return;
        }

        load(service.getPerfil, renderPerfil, "perfil-estado");

        if (page === "home" || page === "projects") {
            load(service.getProyectos, function (data) {
                renderProyectos(data, "proyectos-dinamicos", "proyectos-estado");
            }, "proyectos-estado");
        }

        if (page === "home") {
            load(service.getConocimientos, renderConocimientos, "skills-estado");
            load(service.getExperiencias, renderExperiencia, "experiencia-estado");
            load(service.getFormacion, renderFormacion, "education-estado");
            load(service.getPreguntasFrecuentes, renderPreguntas, "faq-estado");
        }
    }

    global.PortfolioData = Object.freeze({
        init: init,
        utils: Object.freeze({
            safeHttpUrl: safeHttpUrl
        }),
        renderers: Object.freeze({
            renderPerfil: renderPerfil,
            renderProyectos: renderProyectos,
            renderConocimientos: renderConocimientos,
            renderExperiencia: renderExperiencia,
            renderFormacion: renderFormacion,
            renderPreguntas: renderPreguntas
        })
    });
})(window);
