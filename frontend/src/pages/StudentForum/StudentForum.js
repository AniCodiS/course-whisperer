import React, {useState, useEffect} from "react";
import {useNavigate} from 'react-router-dom';
import api, {errorMessage, getUsername} from '../../api';
import Comments from "../Comments";

const StudentForum = () => {
    const navigate = useNavigate();
    const username = getUsername();
    const [posts, setPosts] = useState([]);
    const [showAddPost, setShowAddPost] = useState(false);
    const [showComments, setShowComments] = useState(false);
    const [selectedId, setSelectedId] = useState(null);

    const getPosts = () => {
        return api.get('/post/all').then((data) => {
            setPosts(data.data);
        });
    }
    const vote = async (id, voteType) => {
        try {
            const response = await api.put(`/post/vote/${id}`, null, {params: {vote: voteType}});
            setPosts(prevPosts => prevPosts.map(post => post.id === id ? response.data : post));
        } catch (error) {
            alert(errorMessage(error));
        }
    }
    useEffect(() => {
        getPosts();
    }, []);

    const postTypes = [
        {name: '', value: ''},
        {name: 'Post', value: 'POST'},
        {name: 'Lecture Link', value: 'LECTURELINK'},
        {name: 'Text Book Link', value: 'TEXTBOOKLINK'},
        {name: 'Other', value: 'OTHER'}
    ];

    const [content, setContent] = useState('');
    const [postType, setPostType] = useState('POST');
    const [subject, setSubject] = useState('');

    const handleSubmit = async () => {
        try {
            await api.post('/post/create', {
                subject,
                type: postType,
                content,
            }).then((response) => {
                if (response.status === 200) {
                    setPosts([...posts, response.data]);
                    handleAddPost();
                }
            });
        } catch (error) {
            alert(errorMessage(error));
        }
    }

    const handleAddPost = () => {
        if (showAddPost) {
            setContent('');
            setPostType('POST');
            setSubject('')
        }
        setShowAddPost(prev => !prev);
    }

    const [filterObj, setFilterObj] = useState(
        {
            subject: '',
            type: '',
        }
    );

    const handleFilterButton = async () => {
        try {
            const response = await api.get('/post/search', {params: filterObj});
            setPosts(response.data);
        } catch (error) {
            alert(errorMessage(error));
        }
    }

    const deletePost = async (id) => {
        try {
            await api.delete(`/post/delete/${id}`);
            setPosts(prevPosts => prevPosts.filter(post => post.id !== id));
        } catch (error) {
            alert(errorMessage(error));
        }
    };

    const routeChange = () => {
        navigate('/homepage');
    }

    const handleToggleComments = (item) => {
        if (selectedId === null) {
            setSelectedId(item.id)
            setShowComments(prevShowComments => !prevShowComments);
        }
        else  if (selectedId !== null && selectedId === item.id){
            setShowComments(false);
            setSelectedId(null)
        }
        else{
            setShowComments(true);
            setSelectedId(item.id)
        }
    };

    return (
        <div style={{
            // paddingLeft: 100,
            // paddingRight: 100,
            maxHeight: '100vh',
            overflowY: 'auto',
            padding: 32,
            display: "flex",
            flexDirection: "column",
            gap: 24
        }}>
            <button style={{
                maxWidth: 180,
                borderRadius: 32,
                padding: "10px 24px",
                textAlign: "center",
                fontSize: 14,
                color: 'darkgreen',
                backgroundColor: '#2DAA9424',
                cursor: 'pointer',
            }} onClick={routeChange}>Go to Homepage
            </button>
            <div
                style={{
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "space-between",
                    flexDirection: "row",
                }}>
                <div style={{display: "flex", flexDirection: "column"}}>
                    <span style={{fontSize: 30, fontWeight: "500", color: "#506C68"}}>Student Forum</span>
                    <span style={{fontSize: 16, color: '#2DAA94'}}>Share Your Knowledge Here</span>
                </div>
                <div style={{display: "flex", gap: 10}}>
                    <input style={{
                        borderRadius: 5,
                        borderWidth: 2,
                        borderColor: "#1E7742",
                        outline: 'none',
                        background: '#2DAA9424',
                    }} placeholder=" Enter Subject Name" type="text" value={filterObj.subject}
                           onChange={(e) => setFilterObj({type: filterObj.type, subject: e.target.value})}/>
                    <select style={{
                        borderRadius: 5,
                        borderWidth: 2,
                        borderColor: "#1E7742",
                        fontSize: 14,
                        outline: 'none',
                        backgroundColor: '#2DAA9424',
                    }}
                            value={filterObj.type}
                            onChange={(e) => setFilterObj({type: e.target.value, subject: filterObj.subject})}>
                        {postTypes.map(type => (
                            <option key={type.value} value={type.value}>{type.name}</option>
                        ))}
                    </select>
                    <button onClick={handleFilterButton} style={{
                        backgroundColor: '#2DAA9424',
                        outline: "none",
                        borderRadius: 32,
                        borderColor: "#1E7742",
                        paddingTop: 10,
                        paddingBottom: 10,
                        paddingLeft: 24,
                        paddingRight: 24,
                        textAlign: "center",
                        fontSize: 10,
                        color: '#2DAA94',
                        cursor: "pointer"
                    }}> Filter
                    </button>
                    <button onClick={handleAddPost} style={{
                        backgroundColor: '#2DAA94',
                        outline: "none",
                        borderRadius: 32,
                        borderColor: "#1E7742",
                        paddingTop: 10,
                        paddingBottom: 10,
                        paddingLeft: 24,
                        paddingRight: 24,
                        textAlign: "center",
                        fontSize: 10,
                        color: '#FFFFFF',
                        cursor: "pointer"
                    }}>+ Add new
                    </button>
                </div>
            </div>
            {showAddPost &&
                <div style={{
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "space-between",
                    flexDirection: "column",
                    backgroundColor: '#2DAA9424',
                    outline: "none",
                    border: "none",
                    paddingTop: 10,
                    paddingBottom: 10,
                    paddingLeft: 24,
                    paddingRight: 24,
                    borderRadius: 10,
                    fontSize: 10,
                    color: '#2DAA94',
                    textAlign: "center"
                }}>
                    <div style={{display: "flex", justifyContent: "space-between", width: "100%"}}>
                        <input style={{
                            flex: 1,
                            borderWidth: 2,
                            borderRadius: 4,
                            outline: 'none',
                            borderColor: 'forestgreen'
                        }}
                               type="text" value={subject} onChange={e => setSubject(e.target.value)}
                               placeholder=" Enter your subject here"/>

                        <select style={{
                            flex: 1,
                            marginLeft: 10,
                            borderWidth: 2,
                            borderRadius: 4,
                            borderColor: 'forestgreen',
                            fontSize: 14,
                            outline: 'none'
                        }} value={postType} onChange={(e) => setPostType(e.target.value)}>
                            {postTypes.map(type => (
                                <option key={type.value} value={type.value}>{type.name}</option>
                            ))}
                        </select>
                        <button style={{
                            flex: 1,
                            marginLeft: 10,
                            backgroundColor: '#2DAA94',
                            outline: "none",
                            border: "none",
                            paddingTop: 10,
                            paddingBottom: 10,
                            paddingLeft: 15,
                            paddingRight: 15,
                            borderRadius: 32,
                            textAlign: "center",
                            fontSize: 14,
                            color: '#FFFFFF',
                            cursor: "pointer",
                            boxShadow: 'none'
                        }} onClick={handleSubmit}>submit
                        </button>
                    </div>
                    <textarea style={{
                        marginTop: 10,
                        width: "100%",
                        borderWidth: 2,
                        borderRadius: 4,
                        borderColor: 'forestgreen',
                        fontSize: 14,
                        resize: "vertical",
                        minHeight: 100,
                        boxShadow: 'none',
                        outline: 'none'
                    }}
                              type="textarea" value={content} onChange={e => setContent(e.target.value)}
                              placeholder=" Enter your text"/>
                </div>
            }

            <div style={{
                // paddingLeft: 50,
                // paddingRight: 50,
                autoScroll: true,
                backgroundColor: 'white',
                display: "flex",
                flexDirection: "column",
            }}>
                {posts.map(a => (
                    <div key={a.id} style={{
                        padding: 15,
                        marginBottom: 16,
                        display: "flex",
                        flexDirection: "column",
                        backgroundColor: '#2DAA9424',
                        borderRadius: 10
                    }}>
                        <div
                            style={{
                                display: "flex",
                                alignItems: "center",
                                justifyContent: "space-between",
                                flexDirection: "row",
                            }}>
                            <div
                                style={{
                                    display: "flex",
                                    alignItems: "center",
                                    gap: 12,
                                }}>
                                <div style={{width: 32, height: 32, borderRadius: 16, backgroundColor: "black"}}/>
                                <div style={{display: "flex", flexDirection: "column"}}>
                                    <span style={{fontWeight: "500", color: "#506C68"}}>{a.username}</span>
                                    <span style={{
                                        fontSize: 12,
                                        color: '#2DAA94'
                                    }}>{a.subject} - {a.type.charAt(0) + a.type.substring(1).toLowerCase()}</span></div>
                            </div>
                            <div style={{display: "flex", gap: 8}}>
                                {
                                    username === a.username &&
                                    <button onClick={() => deletePost(a.id)} style={{
                                        backgroundColor: '#2DAA944F',
                                        outline: "none",
                                        border: "none",
                                        paddingTop: 10,
                                        paddingBottom: 10,
                                        paddingLeft: 24,
                                        paddingRight: 24,
                                        borderRadius: 32,
                                        textAlign: "center",
                                        cursor: "pointer",
                                        fontSize: 10,
                                        color: 'white',
                                    }}> Delete
                                    </button>
                                }
                            </div>
                        </div>
                        <span style={{
                            wordWrap: "break-word",
                            color: "black",
                            fontSize: 16,
                            fontWeight: 'normal',
                            padding: '10px',
                            margin: "5px"
                        }}> {a.content}
                        </span>
                        <div style={{display: "flex", alignItems: 'center', justifyContent:'space-between'}}>
                            <button onClick={() => handleToggleComments(a)} style={{
                                fontSize: 15,
                                color: '#2DAA94',
                                outline: "none",
                                border: "none",
                                paddingTop: 10,
                                paddingBottom: 10,
                                paddingLeft: 12,
                                paddingRight: 24,
                                borderRadius: 32,
                                textAlign: "left",
                                cursor: "pointer",
                                backgroundColor: "transparent",
                                width: "7%",
                                display: "inline-block",
                                verticalAlign: "middle",
                                textDecoration: "none"

                            }}> Comments
                            </button>
                            <div style={{textAlign: "right", width: 'auto'}}>
                                <button onClick={() => vote(a.id, "UPVOTE")} style={{
                                    backgroundColor: '#2DAA944F',
                                    outline: "none",
                                    border: "none",
                                    margin: 10,
                                    paddingTop: 10,
                                    paddingBottom: 10,
                                    paddingLeft: 24,
                                    paddingRight: 24,
                                    borderRadius: 32,
                                    fontSize: 10,
                                    color: 'white',
                                    cursor: 'pointer',
                                }}> Upvote {a.upVote}
                                </button>
                                <button onClick={() => vote(a.id, "DOWNVOTE")} style={{
                                    backgroundColor: '#2DAA944F',
                                    outline: "none",
                                    border: "none",
                                    paddingTop: 10,
                                    paddingBottom: 10,
                                    paddingLeft: 24,
                                    paddingRight: 24,
                                    borderRadius: 32,
                                    textAlign: "center",
                                    fontSize: 10,
                                    color: 'white',
                                }}> Downvote {a.downVote}
                                </button>
                            </div>

                        </div>
                        <Comments postId={selectedId} isOpen={showComments && (a.id === selectedId)} />
                    </div>
                ))}
            </div>
        </div>
    )
}

export default StudentForum