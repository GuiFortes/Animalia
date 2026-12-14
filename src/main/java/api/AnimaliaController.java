package api;
import dao.*;
import model.*;
import model.enums.*;
import service.*;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.FileSystemResource;
import java.util.*;
import java.time.Instant;
import java.sql.SQLException;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {
        "http://localhost:8081",
        "http://localhost:19006",
        "http://localhost:3000",
        "https://animalia-mobile-steel.vercel.app"
})
public class AnimaliaController {
 private final AuthService auth=new AuthService();
 private final TrainerDAO trainers=new TrainerDAO();
 private final AnimalDAO animals=new AnimalDAO();
 private final PokedexService pokedex=new PokedexService();
 private final HistoryService history=new HistoryService();
 private final CardService cards=new CardService();
 private final AchievementService achievements=new AchievementService();
 private final Path uploads=Path.of("uploads").toAbsolutePath();
 private final Algorithm algorithm=Algorithm.HMAC256(secret());
 private static String secret(){String s=System.getenv("JWT_SECRET"); if(s==null||s.length()<32)throw new IllegalStateException("Defina JWT_SECRET com pelo menos 32 caracteres");return s;}
 private Trainer trainer(String header)throws SQLException{
  if(header==null||!header.startsWith("Bearer "))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Entre na sua conta");
  try{var token=JWT.require(algorithm).withIssuer("animalia").build().verify(header.substring(7));Trainer t=trainers.findByEmail(token.getSubject());if(t==null||!Integer.toString(t.getId()).equals(token.getClaim("uid").asString()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);return t;}catch(JWTVerificationException e){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Sessão inválida");}
 }
 private Map<String,Object> profile(Trainer t){Map<String,Object> m=new LinkedHashMap<>();m.put("id",t.getId());m.put("username",t.getUsername());m.put("email",t.getEmail());m.put("bio",t.getBio());m.put("avatarUrl",t.getAvatarUrl());m.put("xp",t.getXp());m.put("level",t.getLevel());return m;}
 record Credentials(String username,String email,String password){}
 record ProfileInput(String username,String bio){}
 record Favorite(boolean favorite){}
 @GetMapping("/health") public Object health(){return Map.of("status","ok");}
 @PostMapping("/auth/register") public Object register(@RequestBody Credentials c)throws SQLException{auth.register(Objects.toString(c.username(),""),Objects.toString(c.email(),""),Objects.toString(c.password(),""),Objects.toString(c.password(),""));return login(c);}
 @PostMapping("/auth/login") public Object login(@RequestBody Credentials c)throws SQLException{Trainer t=auth.login(Objects.toString(c.email(),""),Objects.toString(c.password(),""));achievements.processAchievements(t);String token=JWT.create().withIssuer("animalia").withSubject(t.getEmail()).withClaim("uid",Integer.toString(t.getId())).withExpiresAt(Instant.now().plusSeconds(86400)).sign(algorithm);return Map.of("token",token,"user",profile(t));}
 @GetMapping("/me") public Object me(@RequestHeader(value="Authorization",required=false) String h)throws SQLException{return profile(trainer(h));}
 @PutMapping("/me") public Object edit(@RequestHeader("Authorization") String h,@RequestBody ProfileInput p)throws SQLException{Trainer t=trainer(h);new TrainerService().updateProfile(t,Objects.toString(p.username(),""),Objects.toString(p.bio(),""));return profile(t);}
 @GetMapping("/animals") public Object catalog()throws SQLException{return animals.findAll();}
 @GetMapping("/groups") public Object groups()throws SQLException{return new AnimalGroupDAO().findAll();}
 @GetMapping("/animals/{id}") public Object animal(@PathVariable int id)throws SQLException{return Map.of("animal",pokedex.getAnimal(id),"breeds",new BreedDAO().findByAnimalId(id),"variants",new VariantDAO().findByAnimalId(id));}
 @GetMapping("/pokedex") public Object dex(@RequestHeader("Authorization") String h)throws SQLException{return pokedex.getEntries(trainer(h).getId(),DiscoveryFilter.ALL,null,PokedexSort.NAME);}
 @GetMapping("/pokedex/progress") public Object progress(@RequestHeader("Authorization") String h)throws SQLException{return pokedex.getProgress(trainer(h).getId());}
 @GetMapping("/history") public Object history(@RequestHeader("Authorization") String h,@RequestParam(defaultValue="1") int page)throws SQLException{return history.getHistory(trainer(h).getId(),history.createDefaultFilter(),page,100);}
 @PutMapping("/history/{id}/favorite") public Object historyFavorite(@RequestHeader("Authorization") String h,@PathVariable int id,@RequestBody Favorite f)throws SQLException{history.setFavorite(trainer(h).getId(),id,f.favorite());return Map.of("ok",true);}
 @GetMapping("/achievements") public Object achievements(@RequestHeader("Authorization") String h)throws SQLException{return achievements.getAchievements(trainer(h).getId());}
 @GetMapping("/cards") public Object cards(@RequestHeader("Authorization") String h)throws SQLException{return cards.getCollection(trainer(h).getId());}
 @GetMapping("/cards/statistics") public Object stats(@RequestHeader("Authorization") String h)throws SQLException{return cards.getStatistics(trainer(h).getId());}
 @GetMapping("/cards/{id}") public Object card(@RequestHeader("Authorization") String h,@PathVariable int id)throws SQLException{return cards.getCardDetails(trainer(h).getId(),id);}
 @PutMapping("/cards/{id}/favorite") public Object favorite(@RequestHeader("Authorization") String h,@PathVariable int id,@RequestBody Favorite f)throws SQLException{cards.setFavorite(trainer(h).getId(),id,f.favorite());return Map.of("ok",true);}
 @PostMapping(value="/discoveries",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Object discover(@RequestHeader("Authorization") String h,@RequestParam int animalId,@RequestParam(required=false) Integer breedId,@RequestParam(required=false) Integer variantId,@RequestParam MultipartFile photo)throws Exception{
  Trainer t=trainer(h); if(photo.isEmpty())throw new IllegalArgumentException("Envie uma foto");
  BufferedImage img=ImageIO.read(photo.getInputStream());if(img==null)throw new IllegalArgumentException("Imagem inválida (use JPEG ou PNG)");
  int min=Math.min(img.getWidth(),img.getHeight());int quality=min>=1600?5:min>=1080?4:min>=720?3:min>=360?2:1;
  Files.createDirectories(uploads);String name=UUID.randomUUID()+".jpg";Path path=uploads.resolve(name);BufferedImage rgb=new BufferedImage(img.getWidth(),img.getHeight(),BufferedImage.TYPE_INT_RGB);var g=rgb.createGraphics();g.drawImage(img,0,0,null);g.dispose();ImageIO.write(rgb,"jpg",path.toFile());
  try{return new ObservationService().registerDiscovery(t,animalId,breedId,variantId,"/api/photos/"+name,quality,null);}catch(Exception e){Files.deleteIfExists(path);throw e;}
 }
 @GetMapping("/photos/{name}") public ResponseEntity<FileSystemResource> photo(@PathVariable String name){if(!name.matches("[a-f0-9-]{36}\\.jpg"))throw new ResponseStatusException(HttpStatus.NOT_FOUND);Path p=uploads.resolve(name);if(!Files.isRegularFile(p))throw new ResponseStatusException(HttpStatus.NOT_FOUND);return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(new FileSystemResource(p));}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<?> invalid(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("message",Objects.toString(e.getMessage(),"Dados inválidos")));}
 @ExceptionHandler(SQLException.class)
 public ResponseEntity<?> database(SQLException e) {

  e.printStackTrace();

  return ResponseEntity
          .status(e.getErrorCode() == 1062 ? 409 : 500)
          .body(Map.of(
                  "message",
                  e.getErrorCode() == 1062
                          ? "Registro já existente"
                          : "Erro de banco de dados"
          ));
 }
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> status(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",Objects.toString(e.getReason(),"Acesso não autorizado")));}
}
