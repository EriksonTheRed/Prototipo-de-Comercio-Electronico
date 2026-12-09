package servicio;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import javax.ws.rs.core.Application;
import java.sql.*;
import javax.sql.DataSource;
import javax.naming.Context;
import javax.naming.InitialContext;
import java.text.SimpleDateFormat;
import java.security.SecureRandom;
import com.fasterxml.jackson.databind.ObjectMapper;

@Path("usuarios")
public class Servicio extends Application {
  static DataSource pool = null;
  static {
    try {
      String host = System.getenv("MYSQL_HOST");
      String user = System.getenv("MYSQL_USER");
      String password = System.getenv("MYSQL_PASSWORD");
      String dbName = "t92021630081bdgu";
      String url = "jdbc:mysql://" + host + ":3306/" + dbName + "?useSSL=true&requireSSL=true&verifyServerCertificate=false&serverTimezone=UTC";
      com.mysql.cj.jdbc.MysqlDataSource ds = new com.mysql.cj.jdbc.MysqlDataSource();
      ds.setURL(url);
      ds.setUser(user);
      ds.setPassword(password);
      pool = ds;
    } catch(Exception e) { e.printStackTrace(); }
  }
  static ObjectMapper j = new ObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS"));
  static final String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
  static final SecureRandom random = new SecureRandom();

  static String generarToken(int longitud) {
    StringBuilder sb = new StringBuilder(longitud);
    for (int i = 0; i < longitud; i++) sb.append(caracteres.charAt(random.nextInt(caracteres.length())));
    return sb.toString();
  }

  boolean verifica_acceso(Connection c, int id_usuario, String token) throws Exception {
    PreparedStatement s = c.prepareStatement("SELECT 1 FROM usuarios WHERE id_usuario=? AND token=?");
    try {
      s.setInt(1, id_usuario); s.setString(2, token);
      ResultSet rs = s.executeQuery();
      try { return rs.next(); } finally { rs.close(); }
    } finally { s.close(); }
  }

  @GET @Path("login") @Produces(MediaType.APPLICATION_JSON)
  public Response login(@QueryParam("email") String email, @QueryParam("password") String password) throws Exception {
    try {
      Connection c = pool.getConnection();
      try {
        PreparedStatement s = c.prepareStatement("SELECT id_usuario FROM usuarios WHERE email=? AND password=?");
        try {
          s.setString(1, email); s.setString(2, password);
          ResultSet rs = s.executeQuery();
          try {
            if (rs.next()) {
              int id_usuario = rs.getInt(1);
              String token = generarToken(20);
              PreparedStatement s2 = c.prepareStatement("UPDATE usuarios SET token=? WHERE id_usuario=?");
              try { s2.setString(1, token); s2.setInt(2, id_usuario); s2.executeUpdate(); } finally { s2.close(); }
              return Response.ok("{\"id_usuario\":" + id_usuario + ",\"token\":\"" + token + "\"}").build();
            }
            return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
          } finally { rs.close(); }
        } finally { s.close(); }
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @GET @Path("verifica_acceso") @Produces(MediaType.APPLICATION_JSON)
  public Response verifica_acceso(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token) throws Exception {
    try {
      Connection c = pool.getConnection();
      try {
        boolean acceso = verifica_acceso(c, id_usuario, token);
        return Response.ok("{\"acceso\":" + acceso + "}").build();
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @POST @Path("alta_usuario") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
  public Response alta(Usuario usuario) throws Exception {
    try {
      Connection c = pool.getConnection();
      int id_usuario = 0;
      if (usuario.email == null || usuario.email.equals("")) throw new Exception("Se debe ingresar el email");
      if (usuario.password == null || usuario.password.equals("")) throw new Exception("Se debe ingresar la contraseÃƒÂ±a");
      if (usuario.nombre == null || usuario.nombre.equals("")) throw new Exception("Se debe ingresar el nombre");
      if (usuario.apellido_paterno == null || usuario.apellido_paterno.equals("")) throw new Exception("Se debe ingresar el apellido paterno");
      if (usuario.fecha_nacimiento == null) throw new Exception("Se debe ingresar la fecha de nacimiento");
      if (usuario.telefono != null && usuario.telefono < 0) throw new Exception("El tel&#233;fono no puede ser negativo");
      try {
        c.setAutoCommit(false);
        PreparedStatement s = c.prepareStatement("INSERT INTO usuarios(id_usuario,email,password,nombre,apellido_paterno,apellido_materno,fecha_nacimiento,telefono,genero) VALUES (0,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
        try {
          s.setString(1, usuario.email); s.setString(2, usuario.password); s.setString(3, usuario.nombre); s.setString(4, usuario.apellido_paterno);
          if (usuario.apellido_materno != null) s.setString(5, usuario.apellido_materno); else s.setNull(5, Types.VARCHAR);
          s.setTimestamp(6, usuario.fecha_nacimiento);
          if (usuario.telefono != null) s.setLong(7, usuario.telefono); else s.setNull(7, Types.BIGINT);
          if (usuario.genero != null) s.setString(8, usuario.genero); else s.setNull(8, Types.CHAR);
          s.executeUpdate();
          ResultSet rs = s.getGeneratedKeys();
          try { if (rs.next()) id_usuario = rs.getInt(1); } finally { rs.close(); }
          if (id_usuario == 0) throw new Exception("No se pudo obtener el ID del usuario");
        } finally { s.close(); }
        if (usuario.foto != null) {
          PreparedStatement s2 = c.prepareStatement("INSERT INTO fotos_usuarios(id_foto,foto,id_usuario) VALUES (0,?,?)");
          try { s2.setBytes(1, usuario.foto); s2.setInt(2, id_usuario); s2.executeUpdate(); } finally { s2.close(); }
        }
        c.commit();
      } catch (Exception e) { c.rollback(); throw new Exception(e.getMessage()); }
      finally { c.setAutoCommit(true); c.close(); }
      return Response.ok(j.writeValueAsString(new Respuesta("Se dio de alta el usuario"))).build();
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @GET @Path("consulta_usuario") @Produces(MediaType.APPLICATION_JSON)
  public Response consulta(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token) throws Exception {
    try {
      Connection c = pool.getConnection();
      try {
        if (!verifica_acceso(c, id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
        PreparedStatement s = c.prepareStatement("SELECT a.email,a.password,a.nombre,a.apellido_paterno,a.apellido_materno,a.fecha_nacimiento,a.telefono,a.genero,b.foto FROM usuarios a LEFT OUTER JOIN fotos_usuarios b ON a.id_usuario=b.id_usuario WHERE a.id_usuario=?");
        try {
          s.setInt(1, id_usuario);
          ResultSet rs = s.executeQuery();
          try {
            if (rs.next()) {
              Usuario r = new Usuario();
              r.email = rs.getString(1); r.password = rs.getString(2); r.nombre = rs.getString(3); r.apellido_paterno = rs.getString(4); r.apellido_materno = rs.getString(5);
              r.fecha_nacimiento = rs.getTimestamp(6); r.telefono = rs.getObject(7) != null ? rs.getLong(7) : null; r.genero = rs.getString(8); r.foto = rs.getBytes(9);
              return Response.ok(j.writeValueAsString(r)).build();
            }
            return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
          } finally { rs.close(); }
        } finally { s.close(); }
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @PUT @Path("modifica_usuario") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
  public Response modifica(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token, Usuario usuario) throws Exception {
    try {
      Connection c = pool.getConnection();
      try {
        if (!verifica_acceso(c, id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
        if (usuario.email == null || usuario.email.equals("")) throw new Exception("Se debe ingresar el email");
        if (usuario.nombre == null || usuario.nombre.equals("")) throw new Exception("Se debe ingresar el nombre");
        if (usuario.apellido_paterno == null || usuario.apellido_paterno.equals("")) throw new Exception("Se debe ingresar el apellido paterno");
        if (usuario.fecha_nacimiento == null) throw new Exception("Se debe ingresar la fecha de nacimiento");
      if (usuario.telefono != null && usuario.telefono < 0) throw new Exception("El tel&#233;fono no puede ser negativo");
        c.setAutoCommit(false);
        try {
          PreparedStatement s = c.prepareStatement("UPDATE usuarios SET email=?,nombre=?,apellido_paterno=?,apellido_materno=?,fecha_nacimiento=?,telefono=?,genero=? WHERE id_usuario=?");
          try {
            s.setString(1, usuario.email); s.setString(2, usuario.nombre); s.setString(3, usuario.apellido_paterno);
            if (usuario.apellido_materno != null) s.setString(4, usuario.apellido_materno); else s.setNull(4, Types.VARCHAR);
            s.setTimestamp(5, usuario.fecha_nacimiento);
            if (usuario.telefono != null) s.setLong(6, usuario.telefono); else s.setNull(6, Types.BIGINT);
            if (usuario.genero != null) s.setString(7, usuario.genero); else s.setNull(7, Types.CHAR);
            s.setInt(8, id_usuario); s.executeUpdate();
          } finally { s.close(); }
          if (usuario.password != null && !usuario.password.equals("")) {
            PreparedStatement s2 = c.prepareStatement("UPDATE usuarios SET password=? WHERE id_usuario=?");
            try { s2.setString(1, usuario.password); s2.setInt(2, id_usuario); s2.executeUpdate(); } finally { s2.close(); }
          }
          PreparedStatement s3 = c.prepareStatement("DELETE FROM fotos_usuarios WHERE id_usuario=?");
          try { s3.setInt(1, id_usuario); s3.executeUpdate(); } finally { s3.close(); }
          if (usuario.foto != null) {
            PreparedStatement s4 = c.prepareStatement("INSERT INTO fotos_usuarios(id_foto,foto,id_usuario) VALUES (0,?,?)");
            try { s4.setBytes(1, usuario.foto); s4.setInt(2, id_usuario); s4.executeUpdate(); } finally { s4.close(); }
          }
          c.commit();
          return Response.ok(j.writeValueAsString(new Respuesta("Se modificÃƒÂ³ el usuario"))).build();
        } catch (Exception e) { c.rollback(); throw new Exception(e.getMessage()); }
        finally { c.setAutoCommit(true); }
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @DELETE @Path("borra_usuario") @Produces(MediaType.APPLICATION_JSON)
  public Response borra(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token) throws Exception {
    try {
      Connection c = pool.getConnection();
      try {
        if (!verifica_acceso(c, id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
        PreparedStatement s = c.prepareStatement("SELECT 1 FROM usuarios WHERE id_usuario=?");
        try {
          s.setInt(1, id_usuario);
          ResultSet rs = s.executeQuery();
          try { if (!rs.next()) return Response.status(400).entity(j.writeValueAsString(new Respuesta("El usuario no existe"))).build(); } finally { rs.close(); }
        } finally { s.close(); }
        c.setAutoCommit(false);
        try {
          PreparedStatement s2 = c.prepareStatement("DELETE FROM fotos_usuarios WHERE id_usuario=?");
          try { s2.setInt(1, id_usuario); s2.executeUpdate(); } finally { s2.close(); }
          PreparedStatement s3 = c.prepareStatement("DELETE FROM usuarios WHERE id_usuario=?");
          try { s3.setInt(1, id_usuario); s3.executeUpdate(); } finally { s3.close(); }
          c.commit();
        } catch (Exception e) { c.rollback(); throw new Exception(e.getMessage()); }
        finally { c.setAutoCommit(true); }
        return Response.ok(j.writeValueAsString(new Respuesta("Se borrÃƒÂ³ el usuario"))).build();
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }
}