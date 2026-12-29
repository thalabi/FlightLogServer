package com.kerneldc.flightlogserver.aircraftmaintenance.controller;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kerneldc.flightlogserver.aircraftmaintenance.service.AircrafDetailsService;
import com.kerneldc.flightlogserver.aircraftmaintenance.service.AircrafDetailsService.Tsn;
import com.kerneldc.flightlogserver.aircraftmaintenance.service.UpcomingDueComponentService;
import com.kerneldc.flightlogserver.exception.ApplicationException;
import com.kerneldc.flightlogserver.util.EmailService;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/protected/upcomingDueComponentController")
@RequiredArgsConstructor
@Slf4j
public class UpcomingDueComponentController {

	private static final String LOG_BEGIN = "Begin ...";
	private static final String LOG_END = "End ...";

	private final AircrafDetailsService aircrafDetailsService;

	private final UpcomingDueComponentService upcomingDueComponentService;
	private final EmailService emailService;

	@GetMapping(value = "/getAirtime")
	public ResponseEntity<Tsn> getAirtime() throws ApplicationException {
		var tsn = aircrafDetailsService.getAircraftTsn("C-GQGD");
		return ResponseEntity.ok(tsn);
	}

	public record EmailResponse(String email) {}

	@GetMapping(value = "/getUpcomingDueComponentsEmail")
	public ResponseEntity<EmailResponse> getUpcomingDueComponentsEmail() {
	    return ResponseEntity.ok(new EmailResponse(emailService.getUpcomingDueComponentsEmail()));
	}

	@GetMapping("/emailUpcomingDueComponents")
	public ResponseEntity<Boolean> emailUpcomingDueComponents(
	        @RequestParam("dueDate") @DateTimeFormat(iso = ISO.DATE_TIME) Date toDueDate,
	        @RequestParam("hrsDue") Float toHrsDue,
	        @RequestParam("emailAddress") @NotBlank @Email String emailAddress,
	        @RequestParam("currentAirtime") @Positive Float currentAirtime
			) throws ApplicationException {
		
		LOGGER.info(LOG_BEGIN);
		
		LOGGER.info("toDueDate [{}], toHrsDue [{}], emailAddress [{}], currentAirtime [{}]", toDueDate, toHrsDue, emailAddress, currentAirtime);
		
		upcomingDueComponentService.checkUpcomingDueComponentsNotification(emailAddress, toDueDate, toHrsDue, currentAirtime);
		
		LOGGER.info(LOG_END);
		
		return ResponseEntity.ok(true);
	}

}
