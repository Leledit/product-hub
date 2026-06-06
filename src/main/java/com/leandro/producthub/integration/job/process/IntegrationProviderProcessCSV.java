package com.leandro.producthub.integration.job.process;

import com.github.pjfanning.xlsx.StreamingReader;
import com.leandro.producthub.common.util.FileUtils;
import com.leandro.producthub.integration.job.dto.IntegrationProviderProcess;
import com.leandro.producthub.integration.job.model.IntegrationExecutionData;
import com.leandro.producthub.integration.job.model.SpreadsheetExecutionData;
import com.leandro.producthub.integration.provider.model.ProviderType;
import com.leandro.producthub.product.model.Product;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class IntegrationProviderProcessCSV implements IntegrationProviderProcess {

    @Override
    public ProviderType getProviderType() {
        return ProviderType.CSV;
    }

    @Override
    public List<Product> processProduct(IntegrationExecutionData executionData, String providerId) {

        try {
            SpreadsheetExecutionData spreadsheetExecutionData = (SpreadsheetExecutionData) executionData;

            byte[] fileBytes = FileUtils.loadFileBytes(spreadsheetExecutionData.getFilePath());

            return extractProducts(fileBytes, providerId);
        }catch (Exception e) {
            throw new RuntimeException("Error processing CSV file", e);
        }
    }

    private List<Product> extractProducts(byte[] fileBytes, String providerId) {

        List<Product> products = new ArrayList<>();

        DataFormatter formatter = new DataFormatter();
        Workbook wb = StreamingReader.builder()
                .rowCacheSize(100)
                .bufferSize(1024)
                .open(new ByteArrayInputStream(fileBytes));

        Sheet sheet = wb.getSheetAt(0);

        for (Row row : sheet) {

            if (row == null) {
                break;
            }

            if (row.getRowNum() == 0 || row.getFirstCellNum() > 0) {
                continue;
            }

            String productCode = formatter.formatCellValue(row.getCell(0)).trim();

            if (productCode.isEmpty()) {
                break;
            }

            Product product = new Product();
            try {

                product.setCode(row.getCell(0).getStringCellValue());
                product.setName(row.getCell(1).getStringCellValue());
                product.setDescription(row.getCell(2).getStringCellValue());
                product.setPrice(BigDecimal.valueOf(row.getCell(3).getNumericCellValue()).setScale(2, RoundingMode.HALF_EVEN));
                product.setProviderId(providerId);
                product.setCreatedAt(Instant.now());

                products.add(product);

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error extracting products from CSV file", e);
            }
        }


        return products;
    }
}