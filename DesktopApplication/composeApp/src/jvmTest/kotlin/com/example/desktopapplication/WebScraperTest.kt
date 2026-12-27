package com.example.desktopapplication

import com.fleeksoft.ksoup.Ksoup
import kotlin.test.Test
import kotlin.test.assertEquals

class WebScraperTest {

    @Test
    fun `parseNepremicnina reads type and size from the ad link`() {
        val html = """
            <div class="pzl-item list">
              <img class="pzl-gallery-item" alt="Lokacija: Gorenjska, Kranj" src="slika.jpg">
              <a href="https://nepremicnina.si/nepremicnina/1" class="col-xl-9 about">
                <h1>Gorenjska, Kranj</h1>
                <h2>Poslovni prostor, Industrijski objekt</h2>
                <h3>1517 m<sup>2</sup><span> | </span>SCP</h3>
              </a>
              <div class="price">1.250.000,00 €</div>
            </div>
        """.trimIndent()

        val property = WebScraper.parseNepremicnina(Ksoup.parse(html)).single()

        assertEquals("Poslovni prostor", property.propertyType)
        assertEquals(1517.0, property.size)
        assertEquals("Kranj", property.city)
        assertEquals(1250000.0, property.price)
    }
}
