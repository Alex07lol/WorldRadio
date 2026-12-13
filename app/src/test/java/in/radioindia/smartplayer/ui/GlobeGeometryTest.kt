package `in`.radioindia.smartplayer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobeGeometryTest {
    @Test fun projectionRoundTripsAcrossTheVisibleHemisphere() {
        val point = GlobeCoordinate(25.0, 80.0)
        val projected = GlobeGeometry.project(point, 12.0, 75.0)
        assertTrue(projected.visible)
        val restored = GlobeGeometry.unproject(projected.x, projected.y, 12.0, 75.0)!!
        assertEquals(point.latitude, restored.latitude, 0.0001)
        assertEquals(point.longitude, restored.longitude, 0.0001)
        assertNull(GlobeGeometry.unproject(1.1, 0.0, 0.0, 0.0))
    }

    @Test fun horizonClipsLandAtTheEdgeOfTheGlobe() {
        val edge = GlobeGeometry.horizonIntersection(
            GlobeCoordinate(0.0, 20.0), GlobeCoordinate(0.0, 160.0), 0.0, 0.0
        )
        assertEquals(0.0, edge.depth, 0.0001)
        assertEquals(1.0, edge.x, 0.0001)
        assertFalse(GlobeGeometry.project(GlobeCoordinate(0.0, 160.0), 0.0, 0.0).visible)
    }

    @Test fun countryPolygonsCanBeSelectedByTouchCoordinate() {
        val countries = GlobeGeometry.parse(
            """[{"code":"TT","name":"Test","polygons":[[[[-2,-2],[2,-2],[2,2],[-2,2],[-2,-2]]]]}]"""
        )
        assertNotNull(GlobeGeometry.countryAt(countries, GlobeCoordinate(0.0, 0.0)))
        assertEquals("TT", GlobeGeometry.countryAt(countries, GlobeCoordinate(0.0, 0.0))?.code)
        assertNull(GlobeGeometry.countryAt(countries, GlobeCoordinate(20.0, 20.0)))
    }
}
