package com.example.wasta.service;

import com.example.wasta.dto.FavorDto;
import com.example.wasta.model.Favor;
import com.example.wasta.model.FavorStatus;
import com.example.wasta.model.User;
import com.example.wasta.repository.FavorRepository;
import com.example.wasta.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class FavorService {

    private final FavorRepository favorRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ActivityLogService activityLogService;

    public FavorService(FavorRepository favorRepository, UserRepository userRepository,
                        EmailService emailService, ActivityLogService activityLogService) {
        this.favorRepository = favorRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.activityLogService = activityLogService;
    }

    @Transactional(readOnly = true)
    public List<Favor> findOpen() {
        return favorRepository.findByStatus(FavorStatus.OPEN);
    }

    @Transactional(readOnly = true)
    public List<Favor> findAll() {
        return favorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Favor> findPostedBy(Long userId) {
        return favorRepository.findByPoster(loadUser(userId));
    }

    @Transactional(readOnly = true)
    public List<Favor> findHelpedBy(Long userId) {
        return favorRepository.findByHelper(loadUser(userId));
    }

    public Favor post(FavorDto dto, Long posterId) {
        User poster = loadUser(posterId);
        if (poster.getKarma() < dto.getReward()) {
            throw new IllegalStateException("You don't have enough karma to offer this reward.");
        }
        Favor favor = new Favor(dto.getTitle().trim(), dto.getDescription().trim(), dto.getReward(), poster);
        activityLogService.log(poster, "Posted favor: " + favor.getTitle(), 0);
        return favorRepository.save(favor);
    }

    public Favor accept(Long favorId, Long helperId) {
        Favor favor = loadFavor(favorId);
        User helper = loadUser(helperId);
        if (favor.getPoster().getId().equals(helper.getId())) {
            throw new IllegalStateException("You can't accept your own favor.");
        }
        if (favor.getStatus() != FavorStatus.OPEN) {
            throw new IllegalStateException("This favor is no longer open.");
        }
        favor.setHelper(helper);
        favor.setStatus(FavorStatus.TAKEN);
        Favor saved = favorRepository.save(favor);
        activityLogService.log(helper, "Accepted favor: " + favor.getTitle(), 0);
        emailService.sendFavorAccepted(
                favor.getPoster().getEmail(),
                favor.getPoster().getName(),
                favor.getTitle(),
                helper.getName());
        return saved;
    }

    public Favor complete(Long favorId, Long userId) {
        Favor favor = loadFavor(favorId);
        if (!favor.getPoster().getId().equals(userId)) {
            throw new IllegalStateException("Only the person who posted this favor can complete it.");
        }
        if (favor.getStatus() != FavorStatus.TAKEN) {
            throw new IllegalStateException("This favor has not been accepted yet, or is already done.");
        }
        User poster = favor.getPoster();
        User helper = favor.getHelper();
        if (poster.getKarma() < favor.getReward()) {
            throw new IllegalStateException("Not enough karma to complete this favor.");
        }

        favor.setStatus(FavorStatus.DONE);
        favorRepository.save(favor);

        poster.setKarma(poster.getKarma() - favor.getReward());
        helper.setKarma(helper.getKarma() + favor.getReward());
        userRepository.save(poster);
        userRepository.save(helper);
        activityLogService.log(poster, "Paid for favor: " + favor.getTitle(), -favor.getReward());
        activityLogService.log(helper, "Earned from favor: " + favor.getTitle(), favor.getReward());
        return favor;
    }

    public void delete(Long favorId, Long userId) {
        Favor favor = loadFavor(favorId);
        if (!favor.getPoster().getId().equals(userId)) {
            throw new IllegalStateException("Only the person who posted this favor can delete it.");
        }
        if (favor.getStatus() == FavorStatus.TAKEN) {
            throw new IllegalStateException("You can't delete a favor that someone is working on.");
        }
        favorRepository.delete(favor);
    }

    // AdminController checks the role before calling this method.
    public void adminDelete(Long id) {
        favorRepository.delete(loadFavor(id));
    }

    private Favor loadFavor(Long id) {
        return favorRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Favor not found."));
    }

    private User loadUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("User not found."));
    }
}
