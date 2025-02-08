package al.bruno.tig;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties("location")
public class ImageServiceFactory {
    private String directory;

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }
}
