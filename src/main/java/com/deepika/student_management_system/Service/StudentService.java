package com.deepika.student_management_system.Service;

import com.deepika.student_management_system.Dto.CreateStudentRequestDto;
import com.deepika.student_management_system.Dto.CreateStudentResponseDto;
import com.deepika.student_management_system.Dto.UpdateStudentRequestDto;
import com.deepika.student_management_system.Dto.UpdateStudentResponseDto;
import com.deepika.student_management_system.Entity.Student;
import com.deepika.student_management_system.Exception.DuplicateResourceException;
import com.deepika.student_management_system.Exception.ResourceNotFoundException;
import com.deepika.student_management_system.Repository.StudentRepository;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


import java.time.LocalDateTime;

@Service
public class StudentService {

    private StudentRepository studentRepository ;

    StudentService(StudentRepository studentRepository){
        this.studentRepository = studentRepository;
    }

    public CreateStudentResponseDto createStudent(CreateStudentRequestDto createStudentRequestDto){
        Student student = mapToEntity(createStudentRequestDto);

        if(emailExists(student)){

                throw new DuplicateResourceException("Student with email"+ student.getEmail()+ "already exists");
        }

        Student studentResp = studentRepository.save(student);

        return mapToDto(studentResp);
    }

    public CreateStudentResponseDto getStudent(Long id) {
        Student studentResp = studentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        return mapToDto(studentResp);
    }

    public List<CreateStudentResponseDto> getAllStudent() {
        List<Student> studentList = studentRepository.findByDeletedIsFalse();

        return studentList.stream()
                .map(this::mapToDto)
                .toList();
    }





    public UpdateStudentResponseDto updateStudent(Long id, UpdateStudentRequestDto studentReq) {

        Student existingStudent = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        existingStudent.setName(studentReq.getName());
        existingStudent.setRollNo(studentReq.getRollNo());
        existingStudent.setSubject(studentReq.getSubject());
        existingStudent.setAge(studentReq.getAge());
        existingStudent.setDeleted(false);
        existingStudent.setUpdatedAt(LocalDateTime.now());

        Student savedStudent = studentRepository.save(existingStudent);

        return mapToUpdateDto(savedStudent);
    }

    public void deleteStudent(Long id) {
        Student studentToBeDeleted = studentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        studentRepository.delete(studentToBeDeleted);
    }

    public void deleteStudentSoftly(Long id) {
        Student studentToBeDeleted = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        studentToBeDeleted.setDeleted(true);
        studentRepository.save(studentToBeDeleted);
    }





    private Student mapToEntity(CreateStudentRequestDto createStudentRequestDto){
        Student student =new Student();

        student.setName(createStudentRequestDto.getName());
        student.setAge(createStudentRequestDto.getAge());
        student.setEmail(createStudentRequestDto.getEmail());
        student.setRollNo(createStudentRequestDto.getRollNo());
        student.setSubject(createStudentRequestDto.getSubject());
        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());

        student.setDeleted(false);

        return student;


    }
private CreateStudentResponseDto mapToDto(Student student) {
    CreateStudentResponseDto responseDto = new CreateStudentResponseDto();

    responseDto.setId(student.getId());
    responseDto.setName(student.getName());
    responseDto.setAge(student.getAge());
    responseDto.setEmail(student.getEmail());
    responseDto.setRollNo(student.getRollNo());
    responseDto.setSubject(student.getSubject());
    responseDto.setMessage("Student saved successfully");
    responseDto.setCreatedAt(student.getCreatedAt());
    responseDto.setUpdatedAt(student.getUpdatedAt());

    return responseDto;

}
private UpdateStudentResponseDto mapToUpdateDto(Student student) {
    UpdateStudentResponseDto responseDto = new UpdateStudentResponseDto();

    responseDto.setId(student.getId());
    responseDto.setName(student.getName());
    responseDto.setAge(student.getAge());
    responseDto.setEmail(student.getEmail());
    responseDto.setRollNo(student.getRollNo());
    responseDto.setSubject(student.getSubject());
    responseDto.setMessage("Student updated successfully");
    responseDto.setUpdatedAt(student.getUpdatedAt());

    return responseDto;
}

private boolean emailExists(Student student) {
    return studentRepository.existsByEmail(student.getEmail());
}
}
