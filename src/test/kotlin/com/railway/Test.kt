package test.kotlin.com.railway

import RailwaySolver
import RailwaySystem
import Station
import org.junit.Test
import org.junit.Assert.*

class RailwaySystemTest {

    @Test(timeout = 2000)
    fun testDiamondTopologyWithAccumulation() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 100)
        val s2 = Station(2, 0, 200)
        val s3 = Station(3, 0, 300)
        val s4 = Station(4, 0, 400)

        rs.addStation(s1)
        rs.addStation(s2)
        rs.addStation(s3)
        rs.addStation(s4)

        rs.addEdge(1, 2)
        rs.addEdge(1, 3)
        rs.addEdge(2, 4)
        rs.addEdge(3, 4)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        val expectedS4 = setOf(100, 200, 300)
        assertEquals(expectedS4, result[4])
        assertEquals(setOf(100), result[2])
        assertEquals(setOf(100), result[3])
    }

    @Test(timeout = 2000)
    fun testCircularDependencyStabilization() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 10)
        val s2 = Station(2, 0, 20)
        val s3 = Station(3, 0, 30)

        rs.addStation(s1)
        rs.addStation(s2)
        rs.addStation(s3)

        rs.addEdge(1, 2)
        rs.addEdge(2, 3)
        rs.addEdge(3, 1)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        val expectedContent = setOf(10, 20, 30)
        assertEquals(expectedContent, result[1])
        assertEquals(expectedContent, result[2])
        assertEquals(expectedContent, result[3])
    }

    @Test(timeout = 2000)
    fun testSelectiveUnloadingChain() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 1)
        val s2 = Station(2, 0, 2)
        val s3 = Station(3, 1, 3)
        val s4 = Station(4, 2, 4)
        val s5 = Station(5, 3, 5)

        rs.addStation(s1)
        rs.addStation(s2)
        rs.addStation(s3)
        rs.addStation(s4)
        rs.addStation(s5)

        rs.addEdge(1, 2)
        rs.addEdge(2, 3)
        rs.addEdge(3, 4)
        rs.addEdge(4, 5)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        assertEquals(setOf(1), result[2])
        assertEquals(setOf(1, 2), result[3])
        assertEquals(setOf(2, 3), result[4])
        assertEquals(setOf(3, 4), result[5])
    }

    @Test(timeout = 2000)
    fun testSelfLoopAccumulation() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 10)
        val s2 = Station(2, 0, 20)

        rs.addStation(s1)
        rs.addStation(s2)

        rs.addEdge(1, 2)
        rs.addEdge(2, 2)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        assertEquals(setOf(10, 20), result[2])
    }

    @Test(timeout = 2000)
    fun testComplexMultiBranchingAndMerging() {
        val rs = RailwaySystem()

        val stations = (1..6).map { Station(it, 0, it * 10) }
        stations.forEach { rs.addStation(it) }

        rs.addEdge(1, 2)
        rs.addEdge(1, 3)
        rs.addEdge(2, 4)
        rs.addEdge(2, 5)
        rs.addEdge(3, 5)
        rs.addEdge(4, 6)
        rs.addEdge(5, 6)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        val s6Incoming = result[6] ?: emptySet()

        assertTrue(s6Incoming.containsAll(listOf(10, 20, 40)))
        assertTrue(s6Incoming.containsAll(listOf(10, 20, 50)))
        assertTrue(s6Incoming.containsAll(listOf(10, 30, 50)))

        assertEquals(5, s6Incoming.size)
        assertFalse(s6Incoming.contains(60))
    }

    @Test(timeout = 2000)
    fun testPingPongOscillation() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 5)
        val s2 = Station(2, 5, 10)

        rs.addStation(s1)
        rs.addStation(s2)

        rs.addEdge(1, 2)
        rs.addEdge(2, 1)
        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        assertEquals(setOf(10), result[1])
        assertEquals(setOf(5, 10), result[2])
    }

    @Test(timeout = 2000)
    fun testDisjointGraphIsolates() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 100)
        val s2 = Station(2, 0, 200)
        val s3 = Station(3, 0, 300)

        rs.addStation(s1)
        rs.addStation(s2)
        rs.addStation(s3)

        rs.addEdge(1, 2)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        assertEquals(setOf(100), result[2])

        assert(result[3]!!.isEmpty())
    }

    @Test(timeout = 2000)
    fun testEmptyLoadUnloadOperations() {
        val rs = RailwaySystem()
        val s1 = Station(1, 99, 99)
        val s2 = Station(2, 0, 0)
        val s3 = Station(3, 10, 0)

        rs.addStation(s1)
        rs.addStation(s2)
        rs.addStation(s3)

        rs.addEdge(1, 2)
        rs.addEdge(2, 3)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        assertEquals(setOf(99), result[2])
        assertEquals(setOf(99, 0), result[3])
    }

    @Test(timeout = 2000)
    fun testUnloadNonExistentCargo() {
        val rs = RailwaySystem()
        val s1 = Station(1, 0, 50)
        val s2 = Station(2, 99, 60)

        rs.addStation(s1)
        rs.addStation(s2)
        rs.addEdge(1, 2)

        rs.startingStationId = 1

        val solver = RailwaySolver(rs)
        val result = solver.solve()

        assertEquals(setOf(50), result[2])

        val s2Outgoing = s2.outgoingTrains.flatten().toSet()
        assertTrue(s2Outgoing.contains(50))
        assertTrue(s2Outgoing.contains(60))
    }
}