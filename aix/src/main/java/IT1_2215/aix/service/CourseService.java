package IT1_2215.aix.service;

import IT1_2215.aix.entity.Course;
import IT1_2215.aix.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    // Получить все курсы
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // Получить курс по ID
    public Course getCourseById(Integer id) {
        return courseRepository.findById(id).orElse(null);
    }

    // Создать новый курс
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    // Удалить курс
    public boolean deleteCourse(Integer id) {
        if (courseRepository.existsById(id)) {
            courseRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
