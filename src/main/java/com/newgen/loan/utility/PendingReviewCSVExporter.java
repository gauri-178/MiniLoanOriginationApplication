
package com.newgen.loan.utility;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class PendingReviewCSVExporter {

    public Path exportPendingReviews(
            List<String[]> pendingReviews,
            LocalDate businessDate) throws IOException {

        String fileName = "pending_reviews_"
                + businessDate.toString().replace("-", "")
                + ".csv";

        Path directory = Path.of("reports");

        Files.createDirectories(directory);

        Path filePath = directory.resolve(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8)) {

            writer.write(
                    "ApplicationNumber,CustomerName,Product,"
                    + "RequestedAmount,EMI,Status,SubmittedAt,"
                    + "DaysWaiting,OverdueFlag");

            writer.newLine();

            for (String[] record : pendingReviews) {

                for (int i = 0; i < record.length; i++) {

                    if (i > 0) {
                        writer.write(",");
                    }

                    String value = record[i] == null
                            ? ""
                            : record[i];

                    value = "\"" + value.replace("\"", "\"\"") + "\"";

                    writer.write(value);
                }

                writer.newLine();
            }
        }

        return filePath;
    }
}
