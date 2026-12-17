package com.nexora.crm.model;

import java.util.Collections;
import java.util.List;

/**
 * Aggregated validation preview result for CSV customer imports.
 */
public class CsvImportPreview {

    private String rawCsv;
    private List<CsvImportRow> rows = Collections.emptyList();
    private int validCount;
    private int errorCount;

    public String getRawCsv() {
        return rawCsv;
    }

    public void setRawCsv(String rawCsv) {
        this.rawCsv = rawCsv;
    }

    public List<CsvImportRow> getRows() {
        return rows;
    }

    public void setRows(List<CsvImportRow> rows) {
        this.rows = rows == null ? Collections.emptyList() : rows;
        int ok = 0;
        int err = 0;
        for (CsvImportRow r : this.rows) {
            if (r.isValid()) {
                ok++;
            } else {
                err++;
            }
        }
        this.validCount = ok;
        this.errorCount = err;
    }

    public int getValidCount() {
        return validCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public int getTotalRows() {
        return rows.size();
    }
}
