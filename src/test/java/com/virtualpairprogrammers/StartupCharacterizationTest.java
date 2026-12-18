package com.virtualpairprogrammers;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.annotation.Profile;

import com.virtualpairprogrammers.data.VehicleRepository;
import com.virtualpairprogrammers.domain.Vehicle;

@RunWith(MockitoJUnitRunner.class)
public class StartupCharacterizationTest {

	private static final List<String> ALL_VEHICLES = Arrays.asList("city_truck", "village_truck",
			"small_parcel_service1", "express_delivery1", "dronfield_round", "dronfield_round_b",
			"electronics_pcb_rush_deliveries", "factory_run_a", "factory_run_b", "factory_run_c", "factory_run_d",
			"factory_run_e", "factory_run_f", "factory_run_g", "factory_run_h", "huddersfield_truck_a",
			"huddersfield_truck_b", "local_deliveries_a", "local_deliveries_b", "london_riverside",
			"secret_service_a", "secret_service_b", "secret_service_c", "secret_service_d", "secret_service_e",
			"secret_service_f", "sheffield_truck_a", "sheffield_truck_b", "sheffield_truck_c", "sheffield_truck_d",
			"top_secret", "university_internal_mail_a", "university_internal_mail_b", "university_internal_mail_c",
			"university_internal_mail_d", "university_internal_mail_e", "university_internal_mail_f",
			"university_internal_mail_g");

	@Mock
	private VehicleRepository data;

	@InjectMocks
	private Startup startup;

	private List<String> savedNames(int expectedSaves) {
		ArgumentCaptor<Vehicle> captor = ArgumentCaptor.forClass(Vehicle.class);
		verify(data, times(expectedSaves)).save(captor.capture());
		List<String> names = new ArrayList<>();
		for (Vehicle v : captor.getAllValues()) {
			names.add(v.getName());
		}
		return names;
	}

	@Test
	public void productionCreatesAllThirtyEightVehiclesInOrderWhenNoneExist() {
		startup.new ProductionVersion().populateData();
		assertEquals(38, ALL_VEHICLES.size());
		assertEquals(ALL_VEHICLES, savedNames(38));
	}

	@Test
	public void productionSkipsVehiclesThatAlreadyExist() {
		when(data.findByName("city_truck")).thenReturn(new Vehicle("city_truck"));
		when(data.findByName("top_secret")).thenReturn(new Vehicle("top_secret"));

		startup.new ProductionVersion().populateData();

		List<String> expected = new ArrayList<>(ALL_VEHICLES);
		expected.remove("city_truck");
		expected.remove("top_secret");
		assertEquals(expected, savedNames(36));
	}

	@Test
	public void localDevelopmentCreatesOnlyFirstTwoVehicles() {
		startup.new LocalDevelopmentVersion().populateData();
		assertEquals(Arrays.asList("city_truck", "village_truck"), savedNames(2));
	}

	@Test
	public void localDevelopmentCreatesNothingWhenBothExist() {
		when(data.findByName("city_truck")).thenReturn(new Vehicle("city_truck"));
		when(data.findByName("village_truck")).thenReturn(new Vehicle("village_truck"));
		startup.new LocalDevelopmentVersion().populateData();
		verify(data, never()).save(any(Vehicle.class));
	}

	@Test
	public void innerConfigurationsAreBoundToProfiles() {
		assertArrayEquals(new String[] { "production" },
				Startup.ProductionVersion.class.getAnnotation(Profile.class).value());
		assertArrayEquals(new String[] { "development", "docker-demo" },
				Startup.LocalDevelopmentVersion.class.getAnnotation(Profile.class).value());
	}
}
