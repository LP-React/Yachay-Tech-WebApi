package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.CourseRequest;
import com.cibertec.yachaytech.dto.CourseResponse;

public interface CourseService {
    List<CourseResponse> findAll();
    CourseResponse findById(Long id);
    CourseResponse create(CourseRequest request);
    CourseResponse update(Long id, CourseRequest request);
    void delete(Long id);
}