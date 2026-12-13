package com.example.share.service;

import com.example.share.dao.MaterialDao;
import com.example.share.dao.UserMaterialDao;
import com.example.share.exception.NotFoundException;
import com.example.share.model.Material;
import com.example.share.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class MaterialService {

    private final MaterialDao materialDao;
    private final UserMaterialDao userMaterialDao;
    private final String uploadDir;

    public MaterialService(MaterialDao materialDao, UserMaterialDao userMaterialDao,
                           @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.materialDao = materialDao;
        this.userMaterialDao = userMaterialDao;
        this.uploadDir = uploadDir;
    }

    public Material upload(MultipartFile file, String title, String description, String category, User owner)
            throws IOException {
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot >= 0) {
            ext = originalName.substring(dot);
        }
        String storedName = UUID.randomUUID().toString() + ext;

        Path dir = Paths.get(uploadDir);
        Files.createDirectories(dir);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dir.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        }

        Material m = new Material();
        m.setOwnerId(owner.getId());
        m.setTitle(title);
        m.setDescription(description);
        m.setCategory(category);
        m.setStoredName(storedName);
        m.setOriginalName(originalName);
        m.setSize(file.getSize());
        long id = materialDao.insert(m);
        return materialDao.findById(id);
    }

    public Material getById(long id) {
        Material m = materialDao.findById(id);
        if (m == null) {
            throw new NotFoundException("资料不存在");
        }
        return m;
    }

    public List<Material> list(Long ownerId, String category, String q) {
        return materialDao.list(ownerId, category, q);
    }

    public File loadFile(Material m) {
        return Paths.get(uploadDir).resolve(m.getStoredName()).toFile();
    }

    public void save(long userId, long materialId) {
        getById(materialId);
        userMaterialDao.save(userId, materialId);
    }

    public void unsave(long userId, long materialId) {
        userMaterialDao.unsave(userId, materialId);
    }

    public List<Material> listLibrary(long userId) {
        return materialDao.listLibrary(userId);
    }

    public List<Material> listByPost(long postId) {
        return materialDao.listByPost(postId);
    }
}
