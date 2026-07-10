package com.orangehrm.automation.driverfactory;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.exceptions.DriverInitializationException;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/** Builds a configured local {@link EdgeDriver} (Chromium-based Edge). */
public class EdgeDriverStrategy implements IBrowserStrategy {

    @Override
    public WebDriver createDriver() {
        WebDriverManager.edgedriver().setup();

        ConfigManager config = ConfigManager.getInstance();
        EdgeOptions options = new EdgeOptions();

        if (config.isHeadless()) {
            options.addArguments("--headless=new");
        }
        if (config.isIncognito()) {
            options.addArguments("--inprivate");
        }
        options.setAcceptInsecureCerts(true);

        options.setExperimentalOption("prefs", downloadPreferences(config.getDownloadDir()));

        return new EdgeDriver(options);
    }

    private Map<String, Object> downloadPreferences(String downloadDir) {
        Path path = Paths.get(downloadDir);
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new DriverInitializationException("Could not create Edge download directory: " + path, e);
        }
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", path.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);
        return prefs;
    }
}
