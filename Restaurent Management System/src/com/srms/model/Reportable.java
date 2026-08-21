package com.srms.model;

import java.io.Serializable;

public interface Reportable extends Serializable {
    String generateReport();
    void exportReport(String filePath);
}
