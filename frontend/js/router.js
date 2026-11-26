(function (global) {
    function currentPage() {
        return document.body.dataset.page || "home";
    }

    function onPage(page, handler) {
        if (currentPage() === page) {
            handler(currentPage());
        }
    }

    function onAnyPage(handler) {
        handler(currentPage());
    }

    global.PortfolioRouter = Object.freeze({
        currentPage: currentPage,
        onPage: onPage,
        onAnyPage: onAnyPage
    });
})(window);
