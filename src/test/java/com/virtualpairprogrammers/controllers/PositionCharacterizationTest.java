package com.virtualpairprogrammers.controllers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class PositionCharacterizationTest {

	private Locale savedLocale;
	private TimeZone savedTimeZone;

	@Before
	public void pinLocaleAndTimeZone() {
		// getPrettyTime uses the JVM defaults; pin them so the output is deterministic
		savedLocale = Locale.getDefault();
		savedTimeZone = TimeZone.getDefault();
		Locale.setDefault(Locale.US);
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
	}

	@After
	public void restoreLocaleAndTimeZone() {
		Locale.setDefault(savedLocale);
		TimeZone.setDefault(savedTimeZone);
	}

	@Test
	public void defaultConstructorLeavesEverythingUnset() {
		Position position = new Position();
		assertNull(position.getLat());
		assertNull(position.getLongitude());
		assertNull(position.getTimestamp());
		assertFalse(position.isUpToDate());
		assertNull(position.getVehicleName());
		assertNull(position.getSpeed());
	}

	@Test
	public void fullConstructorSetsAllButSpeed() {
		Date when = new Date(5000L);
		Position position = new Position(new BigDecimal("1.1"), new BigDecimal("2.2"), when, true, "truck");
		assertEquals(new BigDecimal("1.1"), position.getLat());
		assertEquals(new BigDecimal("2.2"), position.getLongitude());
		assertEquals(when, position.getTimestamp());
		assertTrue(position.isUpToDate());
		assertEquals("truck", position.getVehicleName());
		assertNull(position.getSpeed());
	}

	@Test
	public void settersAndGettersRoundTrip() {
		Position position = new Position();
		Date when = new Date(9000L);
		position.setLat(new BigDecimal("3"));
		position.setLongitude(new BigDecimal("4"));
		position.setTimestamp(when);
		position.setUpToDate(true);
		position.setVehicleName("van");
		position.setSpeed("30mph");
		assertEquals(new BigDecimal("3"), position.getLat());
		assertEquals(new BigDecimal("4"), position.getLongitude());
		assertEquals(when, position.getTimestamp());
		assertTrue(position.isUpToDate());
		assertEquals("van", position.getVehicleName());
		assertEquals("30mph", position.getSpeed());
	}

	@Test
	public void prettyTimeWithoutTimestamp() {
		assertEquals("No time given", new Position().getPrettyTime());
	}

	@Test
	public void prettyTimeFormatsTimestampInDefaultZoneAndLocale() {
		Position position = new Position();
		position.setTimestamp(new Date(0L));
		assertEquals("Thu, 1 Jan 1970 00:00:00", position.getPrettyTime());

		// 2020-05-15T13:04:05Z
		position.setTimestamp(new Date(1589547845000L));
		assertEquals("Fri, 15 May 2020 13:04:05", position.getPrettyTime());
	}
}
