package vn.edu.ute.apppasscsinhvin_nhom11.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CampusHubTest {

    @Test
    fun `campus hub stores id and name`() {
        val hub = CampusHub(id = "campus_bk", name = "Cơ sở Bách Khoa")

        assertEquals("campus_bk", hub.id)
        assertEquals("Cơ sở Bách Khoa", hub.name)
    }

    @Test
    fun `campus hub equality compares values`() {
        val hub1 = CampusHub(id = "campus_ktx", name = "KTX Khu A")
        val hub2 = CampusHub(id = "campus_ktx", name = "KTX Khu A")
        val hub3 = CampusHub(id = "campus_ktx_b", name = "KTX Khu B")

        assertEquals(hub1, hub2)
        assertNotEquals(hub1, hub3)
    }
}
