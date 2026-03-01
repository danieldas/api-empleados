package com.example.apiempleados.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apiempleados.data.Persona
import com.example.apiempleados.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PersonalViewModel : ViewModel() {
    private val api = RetrofitClient.instance

    private val _personas = MutableStateFlow<List<Persona>>(emptyList())
    val personas: StateFlow<List<Persona>> = _personas

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        cargarPersonas()
    }
    fun cargarPersonas(){
        viewModelScope.launch {
            _isLoading.value=true
            val response = api.getPersonas()
            if(response.success) {
                _personas.value = response.data
            }
            _isLoading.value=false
        }
    }

    fun guardarPersona(persona: Persona){
        viewModelScope.launch {
            _isLoading.value=true

            if(persona.id==0){
                api.createPersona(persona)
            }
            else{
                api.updatePersona(persona.id, persona)
            }
            cargarPersonas()
            _isLoading.value=false
        }
    }


    fun eliminarPersona(id: Int){
        viewModelScope.launch {
            _isLoading.value=true

            api.deletePersona(id)
            cargarPersonas()
            _isLoading.value=false
        }
    }
}