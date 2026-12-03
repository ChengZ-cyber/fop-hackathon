import ai.AIHelper;
import service.GameEngine;
import service.ReportGenerator;
import service.ShopManager;
import service.StoryManager;
import service.UserManager;
import web.ApiServer;

/**
 * STUB - program entry: load all data, start the server, print the URL.
 * Owner: Cheng (Phase 1)
 * Run from the project root: java -cp out Main
 */
public class Main {

    public static void main(String[] args) {
        // TODO(Cheng): call FileManager.ensureDataFiles() after Yunxian adds it

        AIHelper ai = new AIHelper("config.txt");
        UserManager userManager = new UserManager();
        ShopManager shopManager = new ShopManager();
        StoryManager storyManager = new StoryManager(ai);
        GameEngine gameEngine = new GameEngine(storyManager, ai);
        ReportGenerator reportGenerator = new ReportGenerator(ai);

        // Load order: FRAMEWORK.md section 6.1
        userManager.loadAll();
        shopManager.loadAll(userManager);
        gameEngine.loadLogs();
        storyManager.loadAll();

        ApiServer server = new ApiServer(userManager, shopManager, gameEngine, storyManager, reportGenerator);
        server.start(8080);

        // TODO(Cheng): print "StudyPal is running at http://localhost:8080" and open the browser
        System.out.println("(stub) StudyPal skeleton started.");
    }
}
