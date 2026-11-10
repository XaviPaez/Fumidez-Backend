package com.fumidez.Fumidez.rest;

import com.fumidez.Fumidez.cliente.OrdenRestClient;
import com.fumidez.Fumidez.db.Cliente;
import com.fumidez.Fumidez.dto.clientDto;
import com.fumidez.Fumidez.dto.ordenDto;
import com.fumidez.Fumidez.repository.ClienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cliente")
@Transactional
@ApplicationScope
public class ClienteRest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private OrdenRestClient ordenRestClient;

    @GetMapping
    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    @GetMapping("/clientes")
    public List<clientDto> findAllDtos() {
        System.out.println("Buscar todos");

        List<Cliente> clientes = clienteRepository.findAll();

        return clientes.stream()
                .map(cliente -> {
                    List<ordenDto> ordenDtos = ordenRestClient.findByIdCliente(cliente.getId());

                    clientDto clientDto = new clientDto();


                    clientDto.setId(cliente.getId());
                    clientDto.setNombre(cliente.getNombre());
                    clientDto.setCorreo(cliente.getCorreo());
                    clientDto.setDireccion(cliente.getDireccion());
                    clientDto.setTelefono(cliente.getTelefono());
                    clientDto.setRuc(cliente.getRuc());
                    clientDto.setPersonaEncargada(cliente.getPersonaEncargada());
                    clientDto.setOrdenes(ordenDtos);

                    return clientDto;
                })
                .toList();

    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> findById(@PathVariable Integer id) {
        Optional<Cliente> cliente= clienteRepository.findById(id);
        return cliente.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }


    @PostMapping
    public ResponseEntity<Cliente> create(@RequestBody Cliente cliente) {

        Cliente clienteGuardado =
                clienteRepository.save(cliente);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clienteGuardado);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody Cliente clienteActualizado) {
        System.out.println("Actualizar cliente con ID: " + id);

        return clienteRepository.findById(id)
                .map(clienteExistente -> {
                    clienteExistente.setNombre(clienteActualizado.getNombre());
                    clienteExistente.setCorreo(clienteActualizado.getCorreo());
                    clienteExistente.setDireccion(clienteActualizado.getDireccion());
                    clienteExistente.setTelefono(clienteActualizado.getTelefono());
                    clienteExistente.setRuc(clienteActualizado.getRuc());
                    clienteExistente.setPersonaEncargada(clienteActualizado.getPersonaEncargada());

                    clienteRepository.save(clienteExistente);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente no encontrado."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (clienteRepository.existsById(id)) {
            clienteRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
