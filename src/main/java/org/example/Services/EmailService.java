package org.example.Services;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.example.Entities.Compra;
import org.example.Entities.Enum.EstadoCompra;
import org.example.Entities.Usuario;
import org.example.Repositories.CompraRepository;
import org.example.Repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmailService {

    @Autowired
    private final CompraRepository compraRepository;

    @Autowired
    private final UsuarioRepository usuarioRepository;

    @Value("${sendgrid-api-key}")
    private String sendGridApiKey;

    @Value("${email.from}")
    private String fromEmail;

    @Value("${email.to}")
    private String toEmail;

    public EmailService(CompraRepository compraRepository, UsuarioRepository usuarioRepository) {
        this.compraRepository = compraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private void sendMail(String to, String subject, String body, String replyTo) throws IOException {
        Email from = new Email(fromEmail);
        Email toEmailObj = new Email(to);
        Content content = new Content("text/plain", body);
        Mail mail = new Mail(from, subject, toEmailObj, content);

        if (replyTo != null && !replyTo.isEmpty()) {
            mail.setReplyTo(new Email(replyTo));
        }

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();
        request.setMethod(Method.POST);
        request.setEndpoint("mail/send");
        request.setBody(mail.build());

        Response response = sg.api(request);
        System.out.println("SendGrid status: " + response.getStatusCode());
    }

    @Async
    public void sendEmailAsync(String to, String subject, String body, String replyTo) throws Exception {
        sendMail(to, subject, body, replyTo);
    }

    @Async
    public void sendMailProblem(Usuario usuarioDTO, String message, Compra compra) throws Exception {
        String body = message + ".  Codigo de seguimiento compra: " + compra.getCodigoSeguimiento()
                + " Id compra: " + compra.getId()
                + " Fecha compra: " + compra.getFechaCompra()
                + " Contacto cliente nombre " + usuarioDTO.getNombre() + ": " + usuarioDTO.getMail();

        sendMail(toEmail, usuarioDTO.getNombre(), body, usuarioDTO.getMail());
    }

    @Async
    public void sendEmailChangeState(Long pedidoId, Long idUser, EstadoCompra newState) throws Exception {
        Compra pedido = compraRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("No se encontró el pedido: " + pedidoId));

        Usuario usuario = usuarioRepository.findById(idUser)
                .orElseThrow(() -> new RuntimeException("No se encontro el usuario: " + idUser));

        StringBuilder texto = new StringBuilder();
        texto.append("Hola ").append(usuario.getNombre()).append(",\n\n");
        texto.append("Te informamos que tu pedido ID: ").append(pedido.getId()).append(" ha avanzado.\n\n");
        texto.append("Estado actual: ").append(newState).append("\n");

        if (newState == EstadoCompra.ENVIANDO || newState == EstadoCompra.COMPLETADO) {
            texto.append("Código de seguimiento: ").append(pedido.getCodigoSeguimiento()).append("\n");
        }

        texto.append("\nSi tenés alguna consulta, podés contactarnos respondiendo a este correo.\n\n");
        texto.append("¡Gracias por confiar en Bodega Tierra Noble!");

        sendMail(usuario.getMail(), "Actualización de tu pedido - Bodega Tierra Noble", texto.toString(), null);
    }
}
