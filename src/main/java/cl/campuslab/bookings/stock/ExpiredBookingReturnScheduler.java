package cl.campuslab.bookings.stock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredBookingReturnScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(ExpiredBookingReturnScheduler.class);

    private final BookingStockWorkflow workflow;

    public ExpiredBookingReturnScheduler(
            BookingStockWorkflow workflow
    ) {
        this.workflow = workflow;
    }

    @Scheduled(
            fixedDelayString =
                    "${campuslab.bookings.return-scan-ms:60000}"
    )
    public void returnExpiredBookings() {
        int preparedCount = workflow.prepareExpiredReturns();

        if (preparedCount > 0) {
            log.info(
                    "Se prepararon {} operaciones de stock "
                            + "para reservas vencidas.",
                    preparedCount
            );
        }
    }
}