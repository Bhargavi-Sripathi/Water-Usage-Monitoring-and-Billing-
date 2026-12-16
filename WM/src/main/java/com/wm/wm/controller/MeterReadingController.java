package com.wm.wm.controller;

import com.wm.wm.dto.MeterReadingRequest;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.service.MeterReadingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meter-readings")
@CrossOrigin(origins = "http://localhost:5173")
public class MeterReadingController {

    private final MeterReadingService meterReadingService;

    public MeterReadingController(
            MeterReadingService meterReadingService) {

        this.meterReadingService = meterReadingService;
    }


    // =====================================================
    // ADD METER READING
    // =====================================================

    @PostMapping
    public ResponseEntity<?> addReading(
            @RequestBody MeterReadingRequest request) {

        try {

            MeterReading reading =
                    meterReadingService.addReading(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(reading);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to add meter reading");
        }
    }


    // =====================================================
    // GET COMMUNITY METER READINGS
    // =====================================================

    @GetMapping
    public ResponseEntity<?> getCommunityReadings(
            @RequestParam Long communityId) {

        try {

            List<MeterReading> readings =
                    meterReadingService
                            .getReadingsByCommunity(communityId);

            return ResponseEntity.ok(readings);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to fetch meter readings");
        }
    }


    // =====================================================
    // GET RESIDENT READINGS
    // =====================================================

    @GetMapping("/resident/{residentId}")
    public ResponseEntity<?> getResidentReadings(
            @PathVariable Long residentId) {

        try {

            return ResponseEntity.ok(
                    meterReadingService
                            .getResidentReadings(residentId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to fetch resident readings");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReading(
            @PathVariable Long id) {

        try {

            meterReadingService.deleteReading(id);

            return ResponseEntity.ok(
                    "Meter reading deleted successfully"
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to delete meter reading");
        }
    }
}