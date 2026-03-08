package com.example.medimateadmin.viewmodel

sealed class State(var name: String) {
    object DEFAULT : State("DEFAULT")
    object SUCCESS : State("SUCCESS")
    object LOADING : State("LOADING")
    object FAILED : State("FAILED")
}