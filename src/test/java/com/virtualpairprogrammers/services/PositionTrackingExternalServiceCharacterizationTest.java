package com.virtualpairprogrammers.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import com.virtualpairprogrammers.controllers.Position;
import com.virtualpairprogrammers.data.VehicleRepository;
import com.virtualpairprogrammers.domain.Vehicle;

@RunWith(MockitoJUnitRunner.class)
public class PositionTrackingExternalServiceCharacterizationTest {

	@Mock
	private RemotePositionMicroserviceCalls remoteService;

	@Mock
	private VehicleRepository repository;

	@InjectMocks
	private PositionTrackingExternalService service;

	@Test
	public void remoteResponseIsMarkedUpToDateAndRenamed() {
		Position remote = new Position(new BigDecimal("1"), new BigDecimal("2"), new Date(10L), false, "otherName");
		when(remoteService.getLatestPositionForVehicle("truck")).thenReturn(remote);

		Position result = service.getLatestPositionForVehicleFromRemoteMicroservice("truck");

		assertSame(remote, result);
		assertEquals("truck", result.getVehicleName());
		assertTrue(result.isUpToDate());
		assertEquals(new BigDecimal("1"), result.getLat());
		assertEquals(new BigDecimal("2"), result.getLongitude());
		assertEquals(new Date(10L), result.getTimestamp());
	}

	@Test(expected = NullPointerException.class)
	public void nullRemoteResponseThrowsNpeWhenCalledDirectly() {
		service.getLatestPositionForVehicleFromRemoteMicroservice("truck");
	}

	@Test
	public void fallbackUsesLastKnownVehiclePosition() {
		Vehicle vehicle = new Vehicle("truck");
		vehicle.setLat(new BigDecimal("7"));
		vehicle.setLongitude(new BigDecimal("8"));
		vehicle.setLastRecordedPosition(new Date(20L));
		when(repository.findByName("truck")).thenReturn(vehicle);

		Position result = service.handleExternalServiceDown("truck");

		assertEquals(new BigDecimal("7"), result.getLat());
		assertEquals(new BigDecimal("8"), result.getLongitude());
		assertEquals(new Date(20L), result.getTimestamp());
		assertFalse(result.isUpToDate());
		// current behaviour: the vehicle name is not set on the fallback position
		assertNull(result.getVehicleName());
		assertNull(result.getSpeed());
	}

	@Test(expected = NullPointerException.class)
	public void fallbackForUnknownVehicleThrowsNpe() {
		service.handleExternalServiceDown("ghost");
	}
}
