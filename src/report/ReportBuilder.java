package report;

/**
 * Builder to configure report file names and then build ReportGenerator.
 */
public class ReportBuilder {
    private String correlationFile = "correlation.txt";
    private String defaulterFile = "defaulters.csv";

    public ReportBuilder setCorrelationFile(String correlationFile) {
        this.correlationFile = correlationFile;
        return this;
    }

    public ReportBuilder setDefaulterFile(String defaulterFile) {
        this.defaulterFile = defaulterFile;
        return this;
    }

    public report.ReportGenerator build() {
        return new report.ReportGenerator(correlationFile, defaulterFile);
    }
}

