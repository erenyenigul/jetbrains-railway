package main.kotlin.com.railway

import RailwaySolver

fun main() {
    val railwaySystem = InputHandler.read()

    val solver = RailwaySolver(railwaySystem)
    val result = solver.solve()

    println(result)
}