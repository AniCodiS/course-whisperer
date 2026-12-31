import React, { useState, useEffect } from 'react';
import {useNavigate} from 'react-router-dom';
import api, {errorMessage} from '../api';
import '../styles/GPACalculator.css';

const GPACalculator = () => {
    const navigate = useNavigate();
    const [subjects, setSubjects] = useState([]);
    const [selectedSubject, setSelectedSubject] = useState('');
    const [grade, setGrade] = useState('');
    const [subjectList, setSubjectList] = useState([]);
    const [gpaResult, setGpaResult] = useState(null);

    useEffect(() => {
        const fetchSubjects = async () => {
            try {
                const response = await api.get('/subject/all');
                setSubjects(response.data);
            } catch (error) {
                console.error('Error fetching subjects:', error);
            }
        };

        fetchSubjects();
    }, []);

    const handleSubjectChange = event => {
        setSelectedSubject(event.target.value);
    };

    const handleGradeChange = event => {
        setGrade(event.target.value);
    };

    const handleAddSubject = () => {
        if (selectedSubject && grade) {
            const subjectToAdd = subjects.find(subject => subject.name === selectedSubject);
            const subjectWithGrade = { ...subjectToAdd, grade };
            setSubjectList([...subjectList, subjectWithGrade]);
        }
    };

    const calculateGPA = async () => {
        try {
            const courses = subjectList.map(subject => ({
                grade: subject.grade,
                subjectName: subject.name
            }));

            const calculateGPADTO = {
                courses: courses
            };

            const response = await api.post('/gpa-calculator/calculate', calculateGPADTO);

            setGpaResult(response.data.gpa);
        } catch (error) {
            alert(errorMessage(error));
        }
    };

    const routeChange = () => {
        navigate('/homepage');
    }

    return (
        <div className="gpa-calculator-container">
            <div className="gpa-calculator-title">
                <h2>GPA Calculator</h2>
            </div>
            <div className="input-fields">
                <div className="field">
                    <label htmlFor="subject">Subject:</label>
                    <select id="subject" value={selectedSubject} onChange={handleSubjectChange}>
                        <option value="">Select Subject</option>
                        {subjects.map(subject => (
                            <option key={subject.code} value={subject.name}>{subject.name}</option>
                        ))}
                    </select>
                </div>
                <div className="field">
                    <label htmlFor="grade">Grade:</label>
                    <select id="grade" value={grade} onChange={handleGradeChange}>
                        <option value="">Select Grade</option>
                        {['A', 'B', 'C', 'D', 'E', 'F'].map((grade, index) => (
                            <option key={index} value={grade}>{grade}</option>
                        ))}
                    </select>
                </div>
            </div>
            <button className="add-button" onClick={handleAddSubject}>Add Subject</button>
            <div className="subject-list">
                <h3>Selected Subjects</h3>
                <ul>
                    {subjectList.map((subject, index) => (
                        <li key={index}>{subject.name} - Grade: {subject.grade}</li>
                    ))}
                </ul>
            </div>
            <button className="calculate-button" onClick={calculateGPA}>Calculate GPA</button>
            <button style={{
                position: 'fixed',
                top: '20px',
                left: '20px',
                maxWidth: 200,
                borderRadius: 32,
                padding: "10px 24px",
                textAlign: "center",
                fontSize: 14,
                color: 'white',
                backgroundColor: '#1e90ff',
                cursor: 'pointer',
            }} onClick={routeChange}>Go to Homepage
            </button>
            {gpaResult !== null && (
                <div>
                    <h3>GPA Result: {gpaResult.toFixed(2)}</h3>
                </div>
            )}
        </div>
    );
};

export default GPACalculator;
