const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

function loadRenderers(elementsById = {}) {
    const code = fs.readFileSync(
        path.resolve(__dirname, "..", "js", "renderers.js"),
        "utf8"
    );
    const sandbox = {
        window: {
            PortfolioFirestoreService: {},
            document: {
                getElementById: (id) => elementsById[id] || null,
                querySelector: () => null
            }
        }
    };
    vm.runInNewContext(code, sandbox);
    return sandbox.window.PortfolioData;
}

test("safeHttpUrl acepta URLs http y https validas", () => {
    const { safeHttpUrl } = loadRenderers().utils;
    assert.equal(safeHttpUrl("https://github.com/sergiomansilla-tech"), "https://github.com/sergiomansilla-tech");
    assert.equal(safeHttpUrl("  https://isft182.edu.ar/clementina  "), "https://isft182.edu.ar/clementina");
    assert.equal(safeHttpUrl("http://localhost:8080/portfolio/"), "http://localhost:8080/portfolio/");
});

test("safeHttpUrl rechaza javascript:, data:, vbscript: y protocolos no permitidos", () => {
    const { safeHttpUrl } = loadRenderers().utils;
    const invalidas = [
        "javascript:alert(1)",
        "JAVASCRIPT:alert(1)",
        "  javascript:alert(document.cookie)",
        "data:text/html,<script>alert(1)</script>",
        "vbscript:msgbox(1)",
        "file:///etc/passwd",
        "ftp://example.com/archivo",
        "https://",
        "https://ejemplo.com/\nalert(1)",
        "",
        null,
        undefined,
        123
    ];
    for (const url of invalidas) {
        assert.equal(safeHttpUrl(url), "", `Debio rechazar: ${String(url)}`);
    }
});

test("renderPerfil ignora URLs maliciosas en github y linkedin y conserva enlaces seguros", () => {
    const ghText = { textContent: "github.com/sergiomansilla-tech" };
    const liText = { textContent: "linkedin.com/in/sergiomansilla-data" };
    const ghEl = { href: "https://github.com/sergiomansilla-tech", querySelector: () => ghText };
    const liEl = { href: "https://www.linkedin.com/in/sergiomansilla-data", querySelector: () => liText };

    const api = loadRenderers({
        "contact-github": ghEl,
        "contact-linkedin": liEl
    });

    api.renderers.renderPerfil({
        github: "javascript:alert(1)",
        linkedin: "data:text/html,evil"
    });

    assert.equal(ghEl.href, "https://github.com/sergiomansilla-tech");
    assert.equal(liEl.href, "https://www.linkedin.com/in/sergiomansilla-data");

    api.renderers.renderPerfil({
        github: "https://github.com/sergiomansilla-tech",
        linkedin: "https://www.linkedin.com/in/sergiomansilla-data"
    });
    assert.equal(ghEl.href, "https://github.com/sergiomansilla-tech");
    assert.equal(liEl.href, "https://www.linkedin.com/in/sergiomansilla-data");
});

test("renderProyectos omite el boton Ver codigo cuando githubUrl usa protocolo no permitido", () => {
    const target = { innerHTML: "" };
    const api = loadRenderers({ "proyectos-dinamicos": target });

    api.renderers.renderProyectos([
        { id: "p1", nombre: "Proyecto Seguro", githubUrl: "https://github.com/sergiomansilla-tech/Kiosco-CRM" },
        { id: "p2", nombre: "Proyecto Malicioso", githubUrl: "javascript:alert(1)" },
        { id: "p3", nombre: "Proyecto Data", githubUrl: "vbscript:msgbox(1)" }
    ], "proyectos-dinamicos", "proyectos-estado");

    assert.ok(target.innerHTML.includes("https://github.com/sergiomansilla-tech/Kiosco-CRM"));
    assert.ok(!target.innerHTML.includes("javascript:"));
    assert.ok(!target.innerHTML.includes("vbscript:"));
});
