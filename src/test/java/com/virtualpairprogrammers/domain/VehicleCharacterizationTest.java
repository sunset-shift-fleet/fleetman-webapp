package com.virtualpairprogrammers.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.math.BigDecimal;
import java.util.Date;

import org.junit.Test;

public class VehicleCharacterizationTest {

	@Test
	public void defaultConstructorLeavesEverythingUnset() {
		Vehicle vehicle = new Vehicle();
		assertEquals(0L, vehicle.getId());
		assertNull(vehicle.getName());
		assertEquals(0, vehicle.getOdometer());
		assertNull(vehicle.getStatus());
		assertNull(vehicle.getLat());
		assertNull(vehicle.getLongitude());
		assertNull(vehicle.getLastRecordedPosition());
		assertNull(vehicle.getCurrentDriver());
		assertNull(vehicle.getChassisNumber());
	}

	@Test
	public void nameConstructorSetsOnlyName() {
		Vehicle vehicle = new Vehicle("city_truck");
		assertEquals("city_truck", vehicle.getName());
		assertEquals(0L, vehicle.getId());
		assertNull(vehicle.getLat());
	}

	@Test
	public void gettersReturnWhatSettersStored() {
		Vehicle vehicle = new Vehicle();
		Date seen = new Date(1000L);
		vehicle.setId(42L);
		vehicle.setName("truck");
		vehicle.setOdometer(1234);
		vehicle.setStatus("active");
		vehicle.setLat(new BigDecimal("53.38207"));
		vehicle.setLongitude(new BigDecimal("-1.48423"));
		vehicle.setLastRecordedPosition(seen);
		vehicle.setCurrentDriver("Fred");
		vehicle.setChassisNumber("CH-1");

		assertEquals(42L, vehicle.getId());
		assertEquals("truck", vehicle.getName());
		assertEquals(1234, vehicle.getOdometer());
		assertEquals("active", vehicle.getStatus());
		assertEquals(new BigDecimal("53.38207"), vehicle.getLat());
		assertEquals(new BigDecimal("-1.48423"), vehicle.getLongitude());
		assertEquals(seen, vehicle.getLastRecordedPosition());
		assertEquals("Fred", vehicle.getCurrentDriver());
		assertEquals("CH-1", vehicle.getChassisNumber());
	}

	@Test
	public void toStringWithNoPositionPrintsNulls() {
		assertEquals("null odometer 0 last seen at null at null,null", new Vehicle().toString());
	}

	@Test
	public void toStringIncludesNameOdometerAndCoordinates() {
		Vehicle vehicle = new Vehicle("truck");
		vehicle.setOdometer(7);
		vehicle.setLat(new BigDecimal("1.50"));
		vehicle.setLongitude(new BigDecimal("-2.25"));
		// status, driver and chassis number are not part of toString
		vehicle.setStatus("ignored");
		assertEquals("truck odometer 7 last seen at null at 1.50,-2.25", vehicle.toString());
	}
}
