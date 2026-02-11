package main.kotlin.com.railway

import RailwaySystem
import Station

object InputHandler {

    private fun readlnAsIntList(): List<Int> {
        return readln().trim().split(Regex("\\s+")).map { it.toInt() }
    }

    fun read(): RailwaySystem {
        val railwaySystem = RailwaySystem()

        val (S,T) = readlnAsIntList()

        for (i in 1..S) {
            val (s, cUnload, cLoad) = readlnAsIntList()
            railwaySystem.addStation(Station(s, cUnload, cLoad))
        }

        for (i in 1..T) {
            val (sFrom, sTo) = readlnAsIntList()
            railwaySystem.addEdge(sFrom, sTo)
        }

        railwaySystem.startingStationId = readlnAsIntList()[0]

        return railwaySystem
    }
}