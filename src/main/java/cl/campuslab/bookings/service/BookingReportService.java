package cl.campuslab.bookings.service;

import cl.campuslab.bookings.entity.Booking;
import cl.campuslab.bookings.repository.BookingRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingReportService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final BookingRepository bookingRepository;

    public BookingReportService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generarReporte(String userId, Long resourceId) {
        List<Booking> reservas =
                bookingRepository.findAllForReport(userId, resourceId);

        SXSSFWorkbook workbook = new SXSSFWorkbook(100);
        workbook.setCompressTempFiles(true);

        try (
                workbook;
                ByteArrayOutputStream output = new ByteArrayOutputStream()
        ) {
            Sheet sheet = workbook.createSheet("Reservas");
            String[] encabezados = {
                    "Reserva",
                    "Usuario",
                    "Recurso",
                    "ID del recurso",
                    "Inicio",
                    "Término",
                    "Motivo",
                    "Cantidad",
                    "Estado",
                    "Estado pendiente",
                    "Stock reservado",
                    "Fecha de creación"
            };

            CellStyle estiloEncabezado = workbook.createCellStyle();
            Font fuenteEncabezado = workbook.createFont();
            fuenteEncabezado.setBold(true);
            fuenteEncabezado.setColor(IndexedColors.WHITE.getIndex());
            estiloEncabezado.setFont(fuenteEncabezado);
            estiloEncabezado.setFillForegroundColor(
                    IndexedColors.DARK_BLUE.getIndex()
            );
            estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row filaEncabezado = sheet.createRow(0);

            for (int columna = 0; columna < encabezados.length; columna++) {
                filaEncabezado
                        .createCell(columna)
                        .setCellValue(encabezados[columna]);

                filaEncabezado
                        .getCell(columna)
                        .setCellStyle(estiloEncabezado);
            }

            int numeroFila = 1;

            for (Booking reserva : reservas) {
                Row fila = sheet.createRow(numeroFila++);

                texto(fila, 0, reserva.getId());
                texto(fila, 1, reserva.getUserEmail());
                texto(fila, 2, reserva.getResourceName());
                texto(fila, 3, reserva.getResourceId());
                texto(fila, 4, fecha(reserva.getStartDateTime()));
                texto(fila, 5, fecha(reserva.getEndDateTime()));
                texto(fila, 6, reserva.getPurpose());
                texto(fila, 7, reserva.getQuantity());
                texto(
                        fila,
                        8,
                        reserva.getStatus() == null
                                ? ""
                                : reserva.getStatus().name()
                );
                texto(
                        fila,
                        9,
                        reserva.getPendingStatus() == null
                                ? ""
                                : reserva.getPendingStatus().name()
                );
                texto(
                        fila,
                        10,
                        Boolean.TRUE.equals(reserva.getStockReserved())
                                ? "Sí"
                                : "No"
                );
                texto(fila, 11, fecha(reserva.getCreatedAt()));
            }

            int[] anchos = {
                    12, 34, 32, 16, 22, 22,
                    42, 12, 22, 22, 18, 22
            };

            for (int columna = 0; columna < anchos.length; columna++) {
                sheet.setColumnWidth(columna, anchos[columna] * 256);
            }

            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(
                    new CellRangeAddress(
                            0,
                            numeroFila - 1,
                            0,
                            encabezados.length - 1
                    )
            );

            workbook.write(output);
            return output.toByteArray();

        } catch (IOException error) {
            throw new IllegalStateException(
                    "No se pudo generar el reporte de reservas.",
                    error
            );
        } finally {
            workbook.dispose();
        }
    }

    private void texto(Row fila, int columna, Object valor) {
        fila.createCell(columna).setCellValue(
                valor == null ? "" : valor.toString()
        );
    }

    private String fecha(java.time.LocalDateTime valor) {
        return valor == null ? "" : DATE_FORMAT.format(valor);
    }
}