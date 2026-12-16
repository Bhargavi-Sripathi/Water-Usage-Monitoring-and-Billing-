package com.wm.wm.scheduler;

import com.wm.wm.service.LateFeeService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LateFeeScheduler {

    private final LateFeeService lateFeeService;

    public LateFeeScheduler(LateFeeService lateFeeService) {
        this.lateFeeService = lateFeeService;
    }

    @Scheduled(fixedRate = 60000)
    public void applyLateFeesDaily() {

        int updatedInvoices =
                lateFeeService.applyLateFeesForAllInvoices();

        int remindersSent =
                lateFeeService.sendBillDueReminders();

        System.out.println(
                "Late fee scheduler completed. Updated invoices: "
                        + updatedInvoices
        );

        System.out.println(
                "Bill due reminder scheduler completed. Reminders sent: "
                        + remindersSent
        );
    }
}