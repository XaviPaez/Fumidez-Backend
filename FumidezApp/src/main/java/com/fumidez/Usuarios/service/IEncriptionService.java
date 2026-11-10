package com.fumidez.Usuarios.service;

public interface IEncriptionService {


 String encriptPass(String pass);

 public Boolean verificarEncriptedText(String passEncripted, String passReceived);

}
