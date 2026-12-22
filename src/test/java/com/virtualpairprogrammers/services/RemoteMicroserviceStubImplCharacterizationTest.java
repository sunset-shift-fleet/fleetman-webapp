package com.virtualpairprogrammers.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import com.virtualpairprogrammers.controllers.Position;

/**
 * The stub is random; only range, scale and fixed fields are asserted.
 */
public class RemoteMicroserviceStubImplCharacterizationTest {

	private static void assertWithin(BigDecimal value, String low, String high) {
		assertTrue(value + " < " + low, value.compareTo(new BigDecimal(low)) >= 0);
		assertTrue(value + " > " + high, value.compareTo(new BigDecimal(high)) <= 0);
	}

	@Test
	public void equalBoundsGiveThatValueAtScaleSix() {
		BigDecimal result = RemoteMicroserviceStubImpl.generateRandomBigDecimalFromRange("1.5", "1.5");
		assertEquals(new BigDecimal("1.500000"), result);
	}

	@Test
	public void equalBigDecimalBoundsAreRoundedHalfUpToSixPlaces() {
		BigDecimal result = RemoteMicroserviceStubImpl.generateRandomBigDecimalFromRange(
				new BigDecimal("2.0000005"), new BigDecimal("2.0000005"));
		assertEquals(new BigDecimal("2.000001"), result);
	}

	@Test
	public void rangeResultsStayWithinBoundsWithScaleSix() {
		for (int i = 0; i < 200; i++) {
			BigDecimal value = RemoteMicroserviceStubImpl.generateRandomBigDecimalFromRange("10", "20");
			assertEquals(6, value.scale());
			assertWithin(value, "10", "20");
		}
	}

	@Test
	public void reversedBoundsStillStayBetweenThem() {
		for (int i = 0; i < 200; i++) {
			BigDecimal value = RemoteMicroserviceStubImpl.generateRandomBigDecimalFromRange("20", "10");
			assertEquals(6, value.scale());
			assertWithin(value, "10", "20");
		}
	}

	@Test
	public void latestPositionIsUpToDateNamedAndInsideTheSheffieldBox() {
		RemoteMicroserviceStubImpl stub = new RemoteMicroserviceStubImpl();
		for (int i = 0; i < 50; i++) {
			Position position = stub.getLatestPositionForVehicle("truck");
			assertEquals("truck", position.getVehicleName());
			assertTrue(position.isUpToDate());
			assertNotNull(position.getTimestamp());
			assertEquals(6, position.getLat().scale());
			assertEquals(6, position.getLongitude().scale());
			assertWithin(position.getLat(), "53.37687", "53.38653");
			assertWithin(position.getLongitude(), "-1.49850", "-1.46517");
		}
	}
}
