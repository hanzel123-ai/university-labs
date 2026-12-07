package com.example.lab08;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class CustomListTest {
    @Test
    public void testAddCity_increasesCount() {
        CustomList list = new CustomList();
        int before = list.getCount();
        list.addCity(new City("Estevan", "SK"));
        assertEquals(before + 1, list.getCount());
    }

    @Test
    public void testHasCity(){
        CustomList list = new CustomList();
        City calgary = new City("Calgary", "AB");
        list.addCity(calgary);

        // This will fail initially because hasCity() doesn't exist 
        assertTrue(list.hasCity(calgary));
    }
    @Test
    public void testHasCity_falseWhenNotAdded() {
        CustomList list = new CustomList();
        City edmonton = new City("Edmonton", "AB");
        assertFalse(list.hasCity(edmonton));
    }
    @Test
    public void testDeleteCity_removesCity() {
        CustomList list = new CustomList();
        City c = new City("Edmonton", "AB");
        list.addCity(c);

        list.deleteCity(c);
        assertFalse(list.hasCity(c));
    }
    @Test
    public void testCountCities_countsCorrectly() {
        CustomList list = new CustomList();
        assertEquals(0, list.countCities());

        list.addCity(new City("Vancouver", "BC"));
        list.addCity(new City("Toronto", "ON"));
        assertEquals(2, list.countCities());
    }

}
