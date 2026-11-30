package com.projeto.service;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.io.*;
import java.util.UUID;
import com.projeto.exception.BusinessException;
@Service public class UploadService {
    private final Path directory;
    public UploadService(@Value("${app.upload-dir}") String dir) {
        directory=Path.of(dir).toAbsolutePath().normalize();
    }
    public String salvar(MultipartFile file) throws IOException {
        if(file.isEmpty()||file.getSize()>2*1024*1024)throw BusinessException.invalid("Envie uma imagem PNG ou JPEG de até 2 MB.");
        byte[] bytes=file.getBytes();
        String ext;
        if(bytes.length>=8&&bytes[0]==(byte)137&&bytes[1]==80&&bytes[2]==78&&bytes[3]==71&&bytes[4]==13&&bytes[5]==10&&bytes[6]==26&&bytes[7]==10)ext="png";
        else if(bytes.length>=3&&bytes[0]==(byte)255&&bytes[1]==(byte)216&&bytes[2]==(byte)255)ext="jpg";
        else throw BusinessException.invalid("Formato inválido. Use PNG ou JPEG.");
        var image=javax.imageio.ImageIO.read(new ByteArrayInputStream(bytes));
        if(image==null||image.getWidth()>6000||image.getHeight()>6000)throw BusinessException.invalid("Imagem inválida ou maior que 6000 pixels.");
        Files.createDirectories(directory);
        String name=UUID.randomUUID()+"."+ext;
        Files.write(directory.resolve(name),bytes,StandardOpenOption.CREATE_NEW);
        return "/uploads/"+name;
    }
}
