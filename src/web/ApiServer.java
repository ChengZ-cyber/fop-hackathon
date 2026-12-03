package web;

import service.GameEngine;
import service.ReportGenerator;
import service.ShopManager;
import service.StoryManager;
import service.UserManager;

/**
 * STUB - the web server: serves web/ files and all /api routes.
 * Owner: Cheng (Phase 1)
 */
public class ApiServer {

    private UserManager userManager;
    private ShopManager shopManager;
    private GameEngine gameEngine;
    private StoryManager storyManager;
    private ReportGenerator reportGenerator;

    public ApiServer(UserManager um, ShopManager sm, GameEngine ge, StoryManager st, ReportGenerator rg) {
        this.userManager = um;
        this.shopManager = sm;
        this.gameEngine = ge;
        this.storyManager = st;
        this.reportGenerator = rg;
    }

    public void start(int port) {
        // TODO(Cheng): Phase 1 - HttpServer, thread pool, static files, /api routes (docs/scope-cheng.md section 3.2)
        System.out.println("(stub) ApiServer is not implemented yet (port " + port + ").");
    }
}
