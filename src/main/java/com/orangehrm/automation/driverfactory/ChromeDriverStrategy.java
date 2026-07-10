package com.orangehrm.automation.driverfactory;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.exceptions.DriverInitializationException;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/** Builds a configured local {@link ChromeDriver}. */
public class ChromeDriverStrategy implements IBrowserStrategy {

    @Override
    public WebDriver createDriver() {
        WebDriverManager.chromedriver().setup();

        ConfigManager config = ConfigManager.getInstance();
        ChromeOptions options = new ChromeOptions();

        if (config.isHeadless()) {
            options.addArguments("--headless=new");
        }
        if (config.isIncognito()) {
            options.addArguments("--incognito");
        }
        options.addArguments("--remote-allow-origins=*");
        options.setAcceptInsecureCerts(true);

        options.setExperimentalOption("prefs", downloadPreferences(config.getDownloadDir()));

        return new ChromeDriver(options);
    }

    private Map<String, Object> downloadPreferences(String downloadDir) {
        Path path = Paths.get(downloadDir);
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new DriverInitializationException("Could not create Chrome download directory: " + path, e);
        }
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", path.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("safebrowsing.enabled", true);
        return prefs;
    }
}
