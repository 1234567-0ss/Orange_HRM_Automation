package com.orangehrm.automation.driverfactory;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.exceptions.DriverInitializationException;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Builds a configured local {@link FirefoxDriver}. */
public class FirefoxDriverStrategy implements IBrowserStrategy {

    @Override
    public WebDriver createDriver() {
        WebDriverManager.firefoxdriver().setup();

        ConfigManager config = ConfigManager.getInstance();
        FirefoxOptions options = new FirefoxOptions();

        if (config.isHeadless()) {
            options.addArguments("-headless");
        }
        if (config.isIncognito()) {
            options.addArguments("-private");
        }
        options.setAcceptInsecureCerts(true);
        options.setProfile(downloadProfile(config.getDownloadDir()));

        return new FirefoxDriver(options);
    }

    private FirefoxProfile downloadProfile(String downloadDir) {
        Path path = Paths.get(downloadDir);
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new DriverInitializationException("Could not create Firefox download directory: " + path, e);
        }
        FirefoxProfile profile = new FirefoxProfile();
        profile.setPreference("browser.download.folderList", 2);
        profile.setPreference("browser.download.dir", path.toAbsolutePath().toString());
        profile.setPreference("browser.download.useDownloadDir", true);
        profile.setPreference("browser.helperApps.neverAsk.saveToDisk",
                "application/octet-stream,application/pdf,text/csv,application/vnd.ms-excel,"
                        + "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        profile.setPreference("pdfjs.disabled", true);
        return profile;
    }
}
