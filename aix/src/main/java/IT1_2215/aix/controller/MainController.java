package IT1_2215.aix.controller;

import IT1_2215.aix.entity.*;
import IT1_2215.aix.repository.*;
import IT1_2215.aix.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
public class MainController {
    @Autowired
    private CourseService courseService;
    @Autowired
    private FacultyRepository facultyRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private GradeRepository gradeRepository;
    @Autowired
    private StudentGroupRepository studentGroupRepository;

    @GetMapping("/courses")
    public String homePage(Model model) {
        List<Course> courses = courseService.getAllCourses();
        model.addAttribute("courses", courses);
        model.addAttribute("departments", departmentRepository.findAll());
        return "courses";
    }

    @GetMapping("/admin/details/{id}")
    public String detailsPage(@PathVariable("id") Integer id,
                              Model model) {
        Course course = courseService.getCourseById(id);
        model.addAttribute("course", course);
        model.addAttribute("departments", departmentRepository.findAll());
        return "course_edit";
    }

    @PostMapping("/admin/edit")
    public String editPage(@RequestParam Integer id,
                           @RequestParam String courseName,
                           @RequestParam Integer departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));

        Course course = Course.builder()
                .courseId(id)
                .courseName(courseName)
                .department(department)
                .build();

        courseRepository.save(course);

        return "redirect:/courses";
    }

    @PostMapping("/admin/add")
    public String addCourse(@RequestParam String courseName,
                            @RequestParam Integer departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
        Course course = Course.builder()
                .courseName(courseName)
                .department(department)
                .build();
        courseService.createCourse(course);
        return "redirect:/courses";
    }

    @PostMapping("/admin/delete")
    public String deleteCourse(@RequestParam Integer id) {
        courseService.deleteCourse(id);
        return "redirect:/courses";
    }



    // Faculty: List
    @GetMapping("/faculties")
    public String listFaculties(Model model) {
        List<Faculty> faculties = facultyRepository.findAll();
        model.addAttribute("faculties", faculties);
        return "faculties";
    }

    // Faculty: Add
    @PostMapping("/admin/faculties/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addFaculty(@RequestParam String facultyName, @RequestParam String deanName) {
        Faculty faculty = new Faculty(facultyName, deanName);
        facultyRepository.save(faculty);
        return "redirect:/faculties";
    }

    // Faculty: Edit
    @GetMapping("/admin/faculties/details/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editFaculty(@PathVariable Integer id, Model model) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid faculty ID"));
        model.addAttribute("faculty", faculty);
        return "faculty_edit";
    }

    // Faculty: Update
    @PostMapping("/admin/faculties/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateFaculty(@PathVariable Integer id, @RequestParam String facultyName, @RequestParam String deanName) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid faculty ID"));
        faculty.setFacultyName(facultyName);
        faculty.setDeanName(deanName);
        facultyRepository.save(faculty);
        return "redirect:/faculties";
    }

    // Faculty: Delete
    @GetMapping("/admin/faculties/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteFaculty(@PathVariable Integer id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid faculty ID"));
        facultyRepository.delete(faculty);
        return "redirect:/faculties";
    }

    // Department: List
    @GetMapping("/departments")
    public String listDepartments(Model model) {
        List<Department> departments = departmentRepository.findAll();
        model.addAttribute("departments", departments);
        model.addAttribute("faculties", facultyRepository.findAll());
        return "departments";
    }

    // Department: Add
    @PostMapping("/admin/departments/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addDepartment(@RequestParam String departmentName, @RequestParam Integer facultyId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid faculty ID"));
        Department department = new Department(departmentName, faculty);
        departmentRepository.save(department);
        return "redirect:/departments";
    }

    // Department: Edit
    @GetMapping("/admin/departments/details/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editDepartment(@PathVariable Integer id, Model model) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
        model.addAttribute("department", department);
        model.addAttribute("faculties", facultyRepository.findAll());
        return "department_edit";
    }

    // Department: Update
    @PostMapping("/admin/departments/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateDepartment(@PathVariable Integer id, @RequestParam String departmentName, @RequestParam Integer facultyId) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid faculty ID"));
        department.setDepartmentName(departmentName);
        department.setFaculty(faculty);
        departmentRepository.save(department);
        return "redirect:/departments";
    }

    // Department: Delete
    @GetMapping("/admin/departments/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteDepartment(@PathVariable Integer id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
        departmentRepository.delete(department);
        return "redirect:/departments";
    }

    // Teacher: List
    @GetMapping("/teachers")
    public String listTeachers(Model model) {
        List<Teacher> teachers = teacherRepository.findAll();
        model.addAttribute("teachers", teachers);
        model.addAttribute("departments", departmentRepository.findAll());
        return "teachers";
    }

    // Teacher: Add
    @PostMapping("/admin/teachers/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addTeacher(@RequestParam String firstName, @RequestParam String lastName,
                             @RequestParam String email, @RequestParam String phone,
                             @RequestParam Integer departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
        Teacher teacher = new Teacher(firstName, lastName, email, phone, department);
        teacherRepository.save(teacher);
        return "redirect:/teachers";
    }

    // Teacher: Edit
    @GetMapping("/admin/teachers/details/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editTeacher(@PathVariable Integer id, Model model) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid teacher ID"));
        model.addAttribute("teacher", teacher);
        model.addAttribute("departments", departmentRepository.findAll());
        return "teacher_edit";
    }

    // Teacher: Update
    @PostMapping("/admin/teachers/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateTeacher(@PathVariable Integer id, @RequestParam String firstName, @RequestParam String lastName,
                                @RequestParam String email, @RequestParam String phone, @RequestParam Integer departmentId) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid teacher ID"));
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid department ID"));
        teacher.setFirstName(firstName);
        teacher.setLastName(lastName);
        teacher.setEmail(email);
        teacher.setPhone(phone);
        teacher.setDepartment(department);
        teacherRepository.save(teacher);
        return "redirect:/teachers";
    }

    // Teacher: Delete
    @GetMapping("/admin/teachers/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTeacher(@PathVariable Integer id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid teacher ID"));
        teacherRepository.delete(teacher);
        return "redirect:/teachers";
    }

    // Student: List
    @GetMapping("/students")
    public String listStudents(Model model) {
        List<Student> students = studentRepository.findAll();
        model.addAttribute("students", students);
        model.addAttribute("groups", studentGroupRepository.findAll());
        return "students";
    }

    // Student: Add
    @PostMapping("/admin/students/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addStudent(@RequestParam String firstName, @RequestParam String lastName,
                             @RequestParam LocalDate birthDate, @RequestParam String email,
                             @RequestParam String phone, @RequestParam Integer groupId) {
        StudentGroup group = studentGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid group ID"));
        Student student = new Student(firstName, lastName, birthDate, email, phone, group);
        studentRepository.save(student);
        return "redirect:/students";
    }

    // Student: Edit
    @GetMapping("/admin/students/details/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editStudent(@PathVariable("id") Integer id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));
        model.addAttribute("student", student);
        model.addAttribute("groups", studentGroupRepository.findAll());
        return "student_edit";
    }

    // Student: Update
    @PostMapping("/admin/students/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateStudent(@PathVariable Integer id, @RequestParam String firstName, @RequestParam String lastName,
                                @RequestParam LocalDate birthDate, @RequestParam String email,
                                @RequestParam String phone, @RequestParam Integer groupId) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));
        StudentGroup group = studentGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid group ID"));
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setBirthDate(birthDate);
        student.setEmail(email);
        student.setPhone(phone);
        student.setStudentGroup(group);
        studentRepository.save(student);
        return "redirect:/students";
    }

    // Student: Delete
    @GetMapping("/admin/students/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteStudent(@PathVariable Integer id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));
        studentRepository.delete(student);
        return "redirect:/students";
    }

        // Grade: List
        @GetMapping("/grades")
        public String listGrades(Model model) {
            List<Grade> grades = gradeRepository.findAll();
            model.addAttribute("grades", grades);
            model.addAttribute("students", studentRepository.findAll());
            model.addAttribute("courses", courseRepository.findAll());
            return "grades";
        }

        // Grade: Add
        @PostMapping("/admin/grades/add")
        @PreAuthorize("hasRole('ADMIN')")
        public String addGrade(@RequestParam Integer studentId, @RequestParam Integer courseId,
                @RequestParam Double grade, @RequestParam LocalDate examDate) {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid course ID"));
            Grade newGrade = new Grade(student, course, grade, examDate);
            gradeRepository.save(newGrade);
            return "redirect:/grades";
        }

        // Grade: Edit
        @GetMapping("/admin/grades/details/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        public String editGrade(@PathVariable Integer id, Model model) {
            Grade grade = gradeRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid grade ID"));
            model.addAttribute("grade", grade);
            model.addAttribute("students", studentRepository.findAll());
            model.addAttribute("courses", courseRepository.findAll());
            return "grade_edit";
        }

        // Grade: Update
        @PostMapping("/admin/grades/update/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        public String updateGrade(@PathVariable Integer id, @RequestParam Integer studentId, @RequestParam Integer courseId,
                @RequestParam Double grade, @RequestParam LocalDate examDate) {
            Grade existingGrade = gradeRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid grade ID"));
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid course ID"));
            existingGrade.setStudent(student);
            existingGrade.setCourse(course);
            existingGrade.setGrade(grade);
            existingGrade.setExamDate(examDate);
            gradeRepository.save(existingGrade);
            return "redirect:/grades";
        }

        // Grade: Delete
        @GetMapping("/admin/grades/delete/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        public String deleteGrade(@PathVariable Integer id) {
            Grade grade = gradeRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid grade ID"));
            gradeRepository.delete(grade);
            return "redirect:/grades";
        }
}
