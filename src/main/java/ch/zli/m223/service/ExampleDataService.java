package ch.zli.m223.service;

import java.time.LocalDateTime;
import java.util.List;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Role;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.ApplicationUserRepository;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ExampleDataService {
    @ConfigProperty(name = "punchclock.example-data.enabled", defaultValue = "false")
    boolean enabled;

    @Inject
    EntryRepository entryRepository;

    @Inject
    TagRepository tagRepository;

    @Inject
    CategoryRepository categoryRepository;

    @Inject
    ApplicationUserRepository applicationUserRepository;

    @Inject
    RoleService roleService;

    void start(@Observes StartupEvent event) {
        if (!enabled) {
            return;
        }

        if (entryRepository.count()>0 || categoryRepository.count()>0 || tagRepository.count()>0){
            return;
        }
        createExampleData();
    }

    @Transactional
    public void createExampleData() {
        Role userRole = roleService.ensureRoleExists("User");
        Role adminRole = roleService.ensureRoleExists("Admin");
        createExampleUser("demo-user", "demo-user-password", userRole);
        createExampleUser("demo-admin", "demo-admin-password", adminRole);

        Category work = new Category();
        work.setTitle("Work");
        categoryRepository.persist(work);

        Category personal = new Category();
        personal.setTitle("Personal");
        categoryRepository.persist(personal);

        Tag meeting = new Tag();
        meeting.setTitle("Meeting");
        tagRepository.persist(meeting);

        Tag coding = new Tag();
        coding.setTitle("Coding");
        tagRepository.persist(coding);

        Entry entry1 = new Entry();
        entry1.setCheckIn(LocalDateTime.of(2026, 12, 10, 8, 30));
        entry1.setCheckOut(LocalDateTime.of(2026, 12, 10, 12, 0));
        entry1.setCategory(work);
        entry1.setTags(List.of(coding, meeting));
        entryRepository.persist(entry1);

        Entry entry2 = new Entry();
        entry2.setCheckIn(LocalDateTime.of(2026, 12, 10, 13, 0));
        entry2.setCheckOut(LocalDateTime.of(2026, 12, 10, 17, 0));
        entry2.setCategory(personal);
        entry2.setTags(List.of(meeting));
        entryRepository.persist(entry2);
    }

    private void createExampleUser(String username, String password, Role role) {
        if (applicationUserRepository.findByUsername(username).isPresent()) {
            return;
        }

        ApplicationUser user = new ApplicationUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setRoles(List.of(role));
        applicationUserRepository.persist(user);
    }
}