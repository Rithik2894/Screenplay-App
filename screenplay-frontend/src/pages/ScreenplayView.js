import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import api from "../api";
import "./ScreenplayView.css";
import html2pdf from "html2pdf.js";
import { FaHeart } from "react-icons/fa";


const ScreenplayView = () => {
  const { id } = useParams();
  const [screenplay, setScreenplay] = useState(null);
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState("");
  const [likes, setLikes] = useState(0);
  const [liked, setLiked] = useState(false);



  useEffect(() => {
    const fetchScreenplay = async () => {
      const token = localStorage.getItem("token");
      try {
        const response = await api.get(`/screenplays/${id}`, {
          headers: { Authorization: `Bearer ${token}` },
        });
        setScreenplay(response.data);
      } catch (error) {
        console.error("Error fetching screenplay:", error);
        if (error.response && error.response.status === 404) {
          setScreenplay({ title: "Not Found", logline: "This screenplay does not exist.", content: "" });
        }
      }
	  
	  const fetchComments = async () => {
	    try {
	      const token = localStorage.getItem("token");
	      const res = await api.get(
	        `/screenplays/${id}/comments`,
	        {
	          headers: { Authorization: `Bearer ${token}` },
	        }
	      );
	      setComments(res.data);
	    } catch (err) {
	      console.error("Error loading comments:", err);
	    }
	  };

	  fetchComments();
    };

    fetchScreenplay();
  }, [id]);

  if (!screenplay) {
    return <p>Loading screenplay...</p>;
  }
  
  const handleAddComment = async () => {
    if (!newComment.trim()) return;
    try {
      const token = localStorage.getItem("token");
      const user = JSON.parse(localStorage.getItem("user")); // adjust if different
      const currentUserName = user?.name || "Anonymous";

      await api.post(
        `/screenplays/${id}/comments`,
        { comment: newComment },
        {
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        }
      );

      const newEntry = {
        comment: newComment,
        user: { name: currentUserName },
        createdAt: new Date().toISOString(),
      };

      setComments((prev) => [...prev, newEntry]);
      setNewComment("");
    } catch (err) {
      console.error("Error adding comment:", err);
    }
  };


  const handleDownloadPdf = () => {
    const element = document.getElementById("printable-screenplay");

    if (!element) {
      console.error("Printable element not found!");
      return;
    }

    const opt = {
      margin: 0.5,
      filename: `${screenplay.title || "screenplay"}.pdf`,
      image: { type: "png", quality: 1.0 },
      html2canvas: {
        scale: 5,
        useCORS: true,
        letterRendering: true,
      },
      jsPDF: {
        unit: "in",
        format: "letter",
        orientation: "portrait",
      },
    };

    html2pdf().set(opt).from(element).save();
	
	const fetchLikes = async () => {
	  try {
	    const token = localStorage.getItem("token");
	    const res = await api.get(`/screenplays/${id}/likes`, {
	      headers: { Authorization: `Bearer ${token}` },
	    });
	    setLikes(res.data);
	  } catch (err) {
	    console.error("Failed to fetch like count", err);
	  }
	};

	const fetchLikedStatus = async () => {
	  try {
	    const token = localStorage.getItem("token");
	    // Optional: create this endpoint in backend to check if current user liked
	    const res = await api.get(`/screenplays/${id}/like/status`, {
	      headers: { Authorization: `Bearer ${token}` },
	    });
	    setLiked(res.data); // expect true/false
	  } catch (err) {
	    console.warn("No like status endpoint or user not logged in");
	  }
	};

	fetchLikes();
	fetchLikedStatus(); // if you create that endpoint
	
	


  };
  const handleLikeToggle = async () => {
  	  try {
  	    const token = localStorage.getItem("token");
  	    const config = {
  	      headers: { Authorization: `Bearer ${token}` },
  	    };

  	    if (!liked) {
  	      await api.post(`/screenplays/${id}/like`, {}, config);
  	      setLikes(likes + 1);
  	    } else {
  	      await api.delete(`/screenplays/${id}/like`, config);
  	      setLikes(likes - 1);
  	    }

  	    setLiked(!liked);
  	  } catch (err) {
  	    console.error("Error toggling like:", err);
  	  }
  	};

  return (
    <div>
      <div id="printable-screenplay" className="screenplay-container">
        <h1>{screenplay.title}</h1>
        <p className="logline">{screenplay.logline}</p>
        <div
          className="screenplay-content"
          dangerouslySetInnerHTML={{ __html: screenplay.content }}
        />
      </div>
	  
	  <div className="like-container">
	    <div className="like-wrapper" onClick={handleLikeToggle}>
	      <div className={`heart-icon ${liked ? "liked" : ""}`} />
	      <div className="heart-burst" />
	    </div>
	    <span className="like-count">{likes} {likes === 1 ? "Like" : "Likes"}</span>
	  </div>
	  
      <button className="Pdf-button" onClick={handleDownloadPdf}>
        Download as PDF
      </button>
	  
	  
	  <div className="comment-section">
	    <h3>Comments</h3>
	    <div className="comment-list">
	      {comments.map((comment, idx) => (
	        <div key={idx} className="comment-item">
	          <p><strong>{comment.user?.name || "Anonymous"}:</strong> {comment.comment}</p>
	        </div>
	      ))}
	    </div>
	    <div className="comment-input">
	      <textarea
	        placeholder="Add a comment..."
	        value={newComment}
	        onChange={(e) => setNewComment(e.target.value)}
	      />
	      <button onClick={handleAddComment}>Post</button>
	    </div>
	  </div>
    </div>
	
	
  );
};

export default ScreenplayView;