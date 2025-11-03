package org.example.Services;

import org.example.Entities.AplicarCodigo;
import org.example.Entities.Categoria;
import org.example.Entities.CodigoDescuento;
import org.example.Entities.Usuario;
import org.example.Repositories.CodigoDescuentoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CodigoDescuentoService extends BaseService<CodigoDescuento, Long, CodigoDescuentoRepository>{


    @Override
    public CodigoDescuento save(CodigoDescuento codigoDescuento){

        return repository.save(codigoDescuento);

    }


    public AplicarCodigo validarCodigo(String stringCodigo, Usuario usuario) {
        CodigoDescuento codigo = repository.findByCodigo(stringCodigo);
        if (codigo == null) {
            return new AplicarCodigo(false, 0, 0.0, 0L);
        }
        if (!codigo.isValid()) return new AplicarCodigo(false, 0, 0.0, 0L);

        switch (codigo.getTipoCodigo()) {
            case Publicitario:
                if (codigo.getUsuariosQueUsaron().contains(usuario)) return new AplicarCodigo(false, 0, 0.0, 0L);
                if (codigo.getLimiteUsado() <= 0) return new AplicarCodigo(false, 0, 0.0, 0L);
                break;

            case NuevosUsuarios:
                if (!usuario.usuarioNuevo()) return new AplicarCodigo(false, 0, 0.0, 0L);
                if (codigo.getUsuariosQueUsaron().contains(usuario)) return new AplicarCodigo(false, 0, 0.0, 0L);
                break;

            case Personal:
                if (!codigo.getUsuarioAsignado().equals(usuario)) return new AplicarCodigo(false, 0, 0.0, 0L);
                if (codigo.getUsuariosQueUsaron().contains(usuario)) return new AplicarCodigo(false, 0, 0.0, 0L);
                break;
        }

        return new AplicarCodigo(true, codigo.getPorcentajeDescuento(), codigo.getTope(), codigo.getId());
    }


    public AplicarCodigo aplicarCodigo(Long id, Usuario usuario) {
        CodigoDescuento codigo = repository.findById(id).orElseThrow();
        if (codigo == null || !codigo.isValid()) {
            return new AplicarCodigo(false, 0, 0.0, 0L);
        }

        switch (codigo.getTipoCodigo()) {
            case Publicitario:
                if (codigo.getUsuariosQueUsaron().contains(usuario) || codigo.getLimiteUsado() <= 0)
                    return new AplicarCodigo(false, 0, 0.0, 0L);

                codigo.getUsuariosQueUsaron().add(usuario);
                codigo.setLimiteUsado(codigo.getLimiteUsado() - 1);
                break;

            case NuevosUsuarios:
                if (!usuario.usuarioNuevo() || codigo.getUsuariosQueUsaron().contains(usuario))
                    return new AplicarCodigo(false, 0, 0.0, 0L);
                codigo.getUsuariosQueUsaron().add(usuario);
                break;

            case Personal:
                if (!codigo.getUsuarioAsignado().equals(usuario) || codigo.getUsuariosQueUsaron().contains(usuario))
                    return new AplicarCodigo(false, 0, 0.0, 0L);
                codigo.getUsuariosQueUsaron().add(usuario);
                break;
        }

        repository.save(codigo);
        return new AplicarCodigo(true, codigo.getPorcentajeDescuento(), codigo.getTope(), codigo.getId());
    }


    public Page<CodigoDescuento> getCodigosDescuentosPaginados(int page, int size) throws Exception {
        try {
            Pageable pageable = PageRequest.of(page, size);
            return repository.findAll(pageable);
        }catch (Exception e){
            throw new Exception("Error al obtener códigos de descuento paginados: " + e.getMessage());
        }
    }


}