package com.cuetecash.Service;

import com.cuetecash.dto.NoticeRequestDto;
import com.cuetecash.model.Admin;
import com.cuetecash.model.Notice;
import com.cuetecash.model.User;
import com.cuetecash.repository.AdminRepository;
import com.cuetecash.repository.NoticeRepository;
import com.cuetecash.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeRepository noticeRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private UserRepository userRepository;

    public Notice createNotice(NoticeRequestDto noticeDto, String adminEmail) {
        System.out.println("🔹 NoticeService.createNotice called");
        System.out.println("🔹 Admin email: " + adminEmail);
        System.out.println("🔹 Notice DTO: " + noticeDto);
        
        User adminUser = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        System.out.println("🔹 Admin user found: " + adminUser.getEmail());
        
        Admin admin = adminRepository.findByUser(adminUser)
                .orElseThrow(() -> new RuntimeException("Admin profile not found"));

        System.out.println("🔹 Admin profile found: " + admin.getAdminID());

        Notice notice = new Notice();
        notice.setTitle(noticeDto.getTitle());
        notice.setContent(noticeDto.getContent());
        notice.setNoticeType(noticeDto.getNoticeType());
        notice.setAdmin(admin);
        
        // Parse date or use current time
        if (noticeDto.getPostedAt() != null && !noticeDto.getPostedAt().isEmpty()) {
            try {
                notice.setPostedAt(LocalDateTime.parse(noticeDto.getPostedAt() + "T00:00:00"));
            } catch (Exception e) {
                notice.setPostedAt(LocalDateTime.now());
            }
        } else {
            notice.setPostedAt(LocalDateTime.now());
        }

        System.out.println("🔹 About to save notice: " + notice.getTitle());
        Notice saved = noticeRepository.save(notice);
        System.out.println("🔹 Notice saved successfully with ID: " + saved.getNoticeId());
        
        return saved;
    }

    public List<Notice> getAllNotices() {
        return noticeRepository.findAllByOrderByPostedAtDesc();
    }

    public Notice updateNotice(Long noticeId, NoticeRequestDto noticeDto, String adminEmail) {
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new RuntimeException("Notice not found"));

        // Verify admin exists
        User adminUser = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        adminRepository.findByUser(adminUser)
                .orElseThrow(() -> new RuntimeException("Admin profile not found"));

        // Update notice fields
        notice.setTitle(noticeDto.getTitle());
        notice.setContent(noticeDto.getContent());
        notice.setNoticeType(noticeDto.getNoticeType());
        
        // Parse date if provided
        if (noticeDto.getPostedAt() != null && !noticeDto.getPostedAt().isEmpty()) {
            try {
                notice.setPostedAt(LocalDateTime.parse(noticeDto.getPostedAt() + "T00:00:00"));
            } catch (Exception e) {
                // Keep existing date if parsing fails
            }
        }

        return noticeRepository.save(notice);
    }

    public void deleteNotice(Long noticeId, String adminEmail) {
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new RuntimeException("Notice not found"));

        // Verify admin exists
        User adminUser = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        adminRepository.findByUser(adminUser)
                .orElseThrow(() -> new RuntimeException("Admin profile not found"));

        noticeRepository.delete(notice);
    }

    public Notice getNoticeById(Long noticeId) {
        return noticeRepository.findById(noticeId)
                .orElseThrow(() -> new RuntimeException("Notice not found"));
    }
}
