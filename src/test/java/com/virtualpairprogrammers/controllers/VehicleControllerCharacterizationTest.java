package com.virtualpairprogrammers.controllers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.servlet.ModelAndView;

import com.virtualpairprogrammers.data.VehicleRepository;
import com.virtualpairprogrammers.domain.Vehicle;
import com.virtualpairprogrammers.services.PositionTrackingExternalService;

@RunWith(MockitoJUnitRunner.class)
public class VehicleControllerCharacterizationTest {

	@Mock
	private VehicleRepository data;

	@Mock
	private SimpMessageSendingOperations messagingTemplate;

	@Mock
	private PositionTrackingExternalService externalService;

	@InjectMocks
	private VehicleController controller;

	@Test
	public void newVehicleSavesAndRedirects() {
		Vehicle vehicle = new Vehicle("truck");
		assertEquals("redirect:/website/vehicles/list.html", controller.newVehicle(vehicle));
		verify(data).save(vehicle);
	}

	@Test
	public void deleteVehicleDeletesByIdAndRedirects() {
		assertEquals("redirect:/website/vehicles/list.html", controller.deleteVehicle(5L));
		verify(data).deleteById(5L);
	}

	@Test
	public void renderNewVehicleFormUsesEmptyVehicle() {
		ModelAndView mav = controller.renderNewVehicleForm();
		assertEquals("newVehicle", mav.getViewName());
		Vehicle form = (Vehicle) mav.getModel().get("form");
		assertNull(form.getName());
		assertEquals(1, mav.getModel().size());
		verifyNoInteractions(data);
	}

	@Test
	public void vehiclesCopiesLatestPositionIntoEveryVehicle() {
		Vehicle a = new Vehicle("a");
		Vehicle b = new Vehicle("b");
		when(data.findAll()).thenReturn(Arrays.asList(a, b));
		Date ta = new Date(1000L);
		Date tb = new Date(2000L);
		// Not-up-to-date positions are still copied in this view
		when(externalService.getLatestPositionForVehicleFromRemoteMicroservice("a"))
				.thenReturn(new Position(new BigDecimal("1"), new BigDecimal("2"), ta, true, "a"));
		when(externalService.getLatestPositionForVehicleFromRemoteMicroservice("b"))
				.thenReturn(new Position(new BigDecimal("3"), new BigDecimal("4"), tb, false, "b"));

		ModelAndView mav = controller.vehicles();

		assertEquals("liveTracking", mav.getViewName());
		@SuppressWarnings("unchecked")
		List<Vehicle> vehicles = (List<Vehicle>) mav.getModel().get("vehicles");
		assertEquals(Arrays.asList(a, b), vehicles);
		assertEquals(new BigDecimal("1"), a.getLat());
		assertEquals(new BigDecimal("2"), a.getLongitude());
		assertEquals(ta, a.getLastRecordedPosition());
		assertEquals(new BigDecimal("3"), b.getLat());
		assertEquals(new BigDecimal("4"), b.getLongitude());
		assertEquals(tb, b.getLastRecordedPosition());
	}

	@Test
	public void vehiclesWithNoVehiclesReturnsEmptyList() {
		when(data.findAll()).thenReturn(Collections.<Vehicle>emptyList());
		ModelAndView mav = controller.vehicles();
		assertEquals("liveTracking", mav.getViewName());
		assertTrue(((List<?>) mav.getModel().get("vehicles")).isEmpty());
		verifyNoInteractions(externalService);
	}

	@Test
	public void showVehicleByNameUpdatesVehicleWhenPositionUpToDate() {
		Vehicle vehicle = new Vehicle("truck");
		when(data.findByName("truck")).thenReturn(vehicle);
		Date when = new Date(3000L);
		Position position = new Position(new BigDecimal("5"), new BigDecimal("6"), when, true, "truck");
		when(externalService.getLatestPositionForVehicleFromRemoteMicroservice("truck")).thenReturn(position);

		ModelAndView mav = controller.showVehicleByName("truck");

		assertEquals("vehicleInfo", mav.getViewName());
		@SuppressWarnings("unchecked")
		Map<String, Object> model = (Map<String, Object>) mav.getModel().get("model");
		assertEquals(2, model.size());
		assertSame(vehicle, model.get("vehicle"));
		assertSame(position, model.get("position"));
		assertEquals(new BigDecimal("5"), vehicle.getLat());
		assertEquals(new BigDecimal("6"), vehicle.getLongitude());
		assertEquals(when, vehicle.getLastRecordedPosition());
	}

	@Test
	public void showVehicleByNameLeavesVehicleWhenPositionStale() {
		Vehicle vehicle = new Vehicle("truck");
		vehicle.setLat(new BigDecimal("9"));
		when(data.findByName("truck")).thenReturn(vehicle);
		Position position = new Position(new BigDecimal("5"), new BigDecimal("6"), new Date(3000L), false, "truck");
		when(externalService.getLatestPositionForVehicleFromRemoteMicroservice("truck")).thenReturn(position);

		ModelAndView mav = controller.showVehicleByName("truck");

		@SuppressWarnings("unchecked")
		Map<String, Object> model = (Map<String, Object>) mav.getModel().get("model");
		assertSame(vehicle, model.get("vehicle"));
		assertSame(position, model.get("position"));
		assertEquals(new BigDecimal("9"), vehicle.getLat());
		assertNull(vehicle.getLongitude());
		assertNull(vehicle.getLastRecordedPosition());
	}

	@Test
	public void showVehicleByNameWithUnknownVehicleAndStalePositionPutsNullVehicle() {
		Position position = new Position();
		when(externalService.getLatestPositionForVehicleFromRemoteMicroservice("ghost")).thenReturn(position);

		ModelAndView mav = controller.showVehicleByName("ghost");

		@SuppressWarnings("unchecked")
		Map<String, Object> model = (Map<String, Object>) mav.getModel().get("model");
		assertTrue(model.containsKey("vehicle"));
		assertNull(model.get("vehicle"));
	}

	@Test(expected = NullPointerException.class)
	public void showVehicleByNameWithUnknownVehicleAndFreshPositionThrowsNpe() {
		when(externalService.getLatestPositionForVehicleFromRemoteMicroservice("ghost"))
				.thenReturn(new Position(BigDecimal.ONE, BigDecimal.ONE, new Date(0L), true, "ghost"));
		controller.showVehicleByName("ghost");
	}

	@Test
	public void updatePositionsWithNoVehiclesSendsNothing() {
		when(data.findAll()).thenReturn(Collections.<Vehicle>emptyList());
		controller.updatePositions();
		verifyNoInteractions(messagingTemplate);
		verifyNoInteractions(externalService);
	}
}
