import java.io.IOException;
import java.nio.file.*;

// The first run starts with fictional data. Reopening an existing project never seeds again.
public class ProjectData {
    final DataStore store;
    final Accounts accounts;

    public ProjectData(Path directory) throws IOException, ClassNotFoundException {
        boolean fresh = true;
        for (String file : new String[]{"donors.dat","requests.dat","donations.dat","accounts.properties"})
            if (Files.exists(directory.resolve(file))) fresh = false;
        store = new DataStore(directory);
        accounts = new Accounts(directory);
        if (fresh) {
            accounts.register(Accounts.DEMO_USER,"Demo User",Accounts.DEMO_PASSWORD.toCharArray());
            store.loadDemoData(true,Accounts.DEMO_USER);
        }
    }
}
