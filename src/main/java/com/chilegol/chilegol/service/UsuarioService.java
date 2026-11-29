package com.chilegol.chilegol.service;

import com.chilegol.chilegol.DTO.AuthResponse;
import com.chilegol.chilegol.model.Rol;
import com.chilegol.chilegol.model.Usuario;
import com.chilegol.chilegol.repository.RolRepository;
import com.chilegol.chilegol.repository.UsuarioRepository;
import com.chilegol.chilegol.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario registrar(Usuario usuario) {
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }
        // Si no envían rol desde el frontend, asignar rol CLIENTE (idRol = 3 o buscar por nombre) por defecto
        if (usuario.getRol() == null || usuario.getRol().getIdRol() == null) {
            Rol rolCliente = rolRepository.findAll().stream()
                    .filter(r -> r.getNombre().equalsIgnoreCase("CLIENTE"))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));
            usuario.setRol(rolCliente);
        } else {
            Rol rol = rolRepository.findById(usuario.getRol().getIdRol())
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            usuario.setRol(rol);
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        if (usuario.getDirecciones() != null) {
            usuario.getDirecciones().forEach(dir -> dir.setUsuario(usuario));
        }
        return usuarioRepository.save(usuario);
    }

    public Optional<AuthResponse> login(String correo, String password) {
        return usuarioRepository.findByCorreo(correo)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(u -> new AuthResponse(
                        jwtService.generarToken(u),
                        u.getIdUsuario(),
                        u.getNombre(),
                        u.getCorreo(),
                        u.getRol().getNombre()
                ));
    }
}
