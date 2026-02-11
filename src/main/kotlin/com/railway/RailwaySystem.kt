typealias Train = Set<Int>

class Station(val id: Int, val unloadType: Int, val loadType: Int) {
    val directsTo = mutableSetOf<Station>()
    val directedFrom = mutableSetOf<Station>()

    var incomingTrains = mutableSetOf<Train>()
    var outgoingTrains = mutableSetOf<Train>()
}

class RailwaySystem() {
    var startingStationId: Int = -1
    val stations: MutableMap<Int, Station> = mutableMapOf()

    val startingStation: Station
        get() = stations[startingStationId]!!

    fun addStation(station: Station) {
        stations[station.id] = station
    }

    fun addEdge(from: Int, to: Int) {
        val fromStation = stations[from]
        val toStation = stations[to]

        if (fromStation == null || toStation == null) {
            throw RuntimeException("There is no such station $from or $to")
        }

        fromStation.directsTo.add(toStation)
        toStation.directedFrom.add(fromStation)
    }
}