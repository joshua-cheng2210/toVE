package com.example.tove

// import Ktor client
import java.time.Instant
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// route 902 = Green Line, direction 0 = eastbound toward St Paul, PSPK = Prospect Park
var endpoint : String = "https://svc.metrotransit.org/nextrip/902/0/PSPK"
val bike_time_to_station_s = 5 * 60
val prep_time_s = 5 * 60 

@Serializable
data class Departure(
    val actual : Boolean,
    val departure_time : Long,

)

@Serializable
data class NextTrainPlanning(
    val departures : List<Departure> 
    
    fun liveTrains(text: String): List<Departure> {
        val response = json.decodeFromString<NextTrainPlanning>(getTrainTimes())
        return response.departures.filter { it.actual }
    }
)

fun main() {
    // var time_s : Long = 1797403745
    // println(leaveBy(time_s))
}

fun startPreparingBy(next_train_time_s : Long) : Long {
    return next_train_time_s - bike_time_to_station_s - prep_time_s
}

fun leaveBy(next_train_time_s : Long) : Long {
    return next_train_time_s - bike_time_to_station_s
}

fun canCatch(next_train_time_s : Long) : Boolean {
    val now = Instant.now().epochSecond
    if (now - leaveBy(next_train_time_s) > 0) {
        return false
    } else {
        return true
    }

}

suspend fun getTrainTimes() : String {
    var client = HttpClient(OkHttp)
    var trainTimes_res : String = ""
    
    try{
        trainTimes_res = client.get(endpoint).bodyAsText()

    } catch (error: Exception) {
        println(error)
    } finally {
        client.close()
    }

    return trainTimes_res
}