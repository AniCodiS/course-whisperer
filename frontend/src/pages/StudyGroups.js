import React, { useState, useEffect } from 'react';
import {useNavigate} from 'react-router-dom';
import api, {errorMessage} from '../api';
import '../styles/StudyGroups.css';

const StudyGroups = () => {
    const navigate = useNavigate();
    const [studyGroups, setStudyGroups] = useState([]);
    const [newGroupName, setNewGroupName] = useState('');
    const [newGroupTiming, setNewGroupTiming] = useState('');
    const [newGroupSubject, setNewGroupSubject] = useState('');
    const [filterSubject, setFilterSubject] = useState('');

    useEffect(() => {
        fetchStudyGroups();
    }, []);

    const fetchStudyGroups = async () => {
        try {
            const response = filterSubject
                ? await api.get('/study-group/filter', {params: {subjectName: filterSubject}})
                : await api.get('/study-group/all');
            setStudyGroups(response.data);
        } catch (error) {
            alert(errorMessage(error));
        }
    };

    const handleCreateGroup = async event => {
        event.preventDefault();
        try {
            const response = await api.post('/study-group/create', {
                subjectName: newGroupSubject,
                meetingTime: newGroupTiming || null,
                groupName: newGroupName
            });
            setStudyGroups([...studyGroups, response.data]);
            setNewGroupName('');
            setNewGroupTiming('');
            setNewGroupSubject('');
        } catch (error) {
            alert(errorMessage(error));
        }
    };

    const handleJoinGroup = async (groupName) => {
        try {
            await api.post('/study-group-member/join', {groupName});
            fetchStudyGroups();
        } catch (error) {
            alert(errorMessage(error));
        }
    };

    const handleLeaveGroup = async (groupName) => {
        try {
            await api.post('/study-group-member/leave', {groupName});
            fetchStudyGroups();
        } catch (error) {
            alert(errorMessage(error));
        }
    };

    const handleFilterChange = event => {
        setFilterSubject(event.target.value);
    };

    const handleSearch = () => {
        fetchStudyGroups();
    };

    const routeChange = () => {
        navigate('/homepage');
    }

    return (
        <div className="study-groups-container">
            <div className="create-group">
                <h3>Create Group</h3>
                <form onSubmit={handleCreateGroup}>
                    <div className="input-group">
                        <label htmlFor="newGroupName">Group Name:</label>
                        <input
                            type="text"
                            id="newGroupName"
                            required
                            value={newGroupName}
                            onChange={event => setNewGroupName(event.target.value)}
                        />
                    </div>
                    <div className="input-group">
                        <label htmlFor="newGroupTiming">Meeting Time:</label>
                        <input
                            type="datetime-local"
                            id="newGroupTiming"
                            value={newGroupTiming}
                            onChange={event => setNewGroupTiming(event.target.value)}
                        />
                    </div>
                    <div className="input-group">
                        <label htmlFor="newGroupSubject">Subject:</label>
                        <input
                            type="text"
                            id="newGroupSubject"
                            value={newGroupSubject}
                            onChange={event => setNewGroupSubject(event.target.value)}
                        />
                    </div>
                    <button type="submit">Create Group</button>
                </form>
            </div>
            <div className="filter-section">
                <input
                    type="text"
                    placeholder="Filter by subject name"
                    value={filterSubject}
                    onChange={handleFilterChange}
                />
                <button onClick={handleSearch}>Search</button>
            </div>
            <div className="groups-list">
                <h2>Study Groups</h2>
                {studyGroups.map(group => (
                    <div key={group.groupName} className="group-item">
                        <h3>{group.groupName}</h3>
                        <p>Subject: {group.subjectName}</p>
                        <p>Meeting Time: {group.meetingTime ? new Date(group.meetingTime).toLocaleString() : 'not set'}</p>
                        <p>Members: {group.currentMemberCount} / {group.maxMemberCount}</p>
                        <button onClick={() => handleJoinGroup(group.groupName)}>Join</button>
                        <button onClick={() => handleLeaveGroup(group.groupName)}>Leave</button>
                    </div>
                ))}
            </div>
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
        </div>
    );
};

export default StudyGroups;
