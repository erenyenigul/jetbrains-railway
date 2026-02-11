class RailwaySolver(val rs: RailwaySystem) {

    private var fixpoint: Boolean = true

    private fun visit (station: Station) {
        for (from in station.directedFrom) {
            val isModified = station.incomingTrains.addAll(from.outgoingTrains)
            fixpoint = fixpoint && !isModified
        }

        for (train in station.incomingTrains) {
            val newTrain = train.minus(station.unloadType)
                .plus(station.loadType)

            val isModified = station.outgoingTrains.add(newTrain)
            fixpoint = fixpoint && !isModified
        }
    }

    fun solve(): MutableMap<Int, Set<Int>> {
        rs.startingStation.incomingTrains.add(
            setOf()
        )

        visit(rs.startingStation)

        do {
            fixpoint = true

            for (station in rs.stations.values) {
                visit(station)
            }
        } while (!fixpoint)

        // flatten incoming trains for output formatting
        val result = mutableMapOf<Int, Set<Int>>()
        for (station in rs.stations.values) {
            result[station.id] = station.incomingTrains.flatten().toSet()
        }
        return result
    }
}
