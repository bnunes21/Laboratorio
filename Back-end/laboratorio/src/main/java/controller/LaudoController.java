package controller;

import java.io.InputStream;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import model.bo.LaudoBO;
import model.enums.Perfil;
import model.vo.LaudoVO;

import org.glassfish.jersey.media.multipart.FormDataParam;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

@Path("/laudo")
public class LaudoController {

    private LaudoBO laudoBO = new LaudoBO();
//cadastrar
    @POST
    @Path("/cadastrar")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public LaudoVO cadastrarLaudo(
            @FormDataParam("file") InputStream fileInputStream,
            @FormDataParam("file") FormDataContentDisposition fileMetaData,
            @FormDataParam("laudoVO") InputStream laudoInputStream) throws Exception {

        return laudoBO.cadastrarLaudoBO(laudoInputStream, fileInputStream, fileMetaData );
    }
    @PUT
    @Path("/atualizar")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response atualizarLaudo(
            @FormDataParam("file") InputStream fileInputStream,
            @FormDataParam("file") FormDataContentDisposition fileMetaData,
            @FormDataParam("laudoVO") InputStream laudoInputStream) {

        try {
            LaudoBO bo = new LaudoBO();
            boolean ok = bo.atualizarLaudoBO(laudoInputStream, fileInputStream, fileMetaData);

            if (ok) {
                return Response.ok("{\"sucesso\":true}").build();
            } else {
                return Response.status(400).entity("{\"sucesso\":false}").build();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(500).entity("{\"erro\":\"Falha ao atualizar laudo\"}").build();
        }
    }
  /*  @PUT
    @Path("/atualizar")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Boolean atualizarLaudo(
    		@FormDataParam("file")InputStream fileInputStream,
    		@FormDataParam("file") FormDataContentDisposition fileMetaData,
    		@FormDataParam("laudoVO")InputStream laudoInputStream) throws Exception{
    	LaudoBO laudoBO = new LaudoBO();
    	return laudoBO.atualizarLaudoBO(laudoInputStream, fileInputStream, fileMetaData);
           
        }*/
    
    @GET
    @Path("/download/{idExame}/{perfil}/{idUsuario}")
    @Produces("application/pdf")
    public Response downloadLaudo(
            @PathParam("idExame") int idExame,
            @PathParam("perfil") String perfilStr,
            @PathParam("idUsuario") int idUsuario
    ) {
        try {
            Perfil perfil = Perfil.valueOf(perfilStr);

            LaudoVO laudo = laudoBO.buscarLaudoParaDownload(
                    idExame, perfil, idUsuario
            );

            return Response.ok(laudo.getArquivo())
                    .header("Content-Disposition",
                            "attachment; filename=laudo_exame_" + idExame + ".pdf")
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Acesso negado ao laudo.")
                    .build();
        }
    }
    
    @GET
    @Path("/buscarPorExame/{idExame}")
    @Produces(MediaType.APPLICATION_JSON)
    public LaudoVO buscarPorExame(@PathParam("idExame") int idExame) {
        return laudoBO.buscarPorExame(idExame);
    }

}
