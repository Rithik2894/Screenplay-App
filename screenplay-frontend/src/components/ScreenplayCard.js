import React from "react";
import "./ScreenplayCard.css"; // 
const ScreenplayCard = ({ screenplay }) => {
  const handleView = () => {
    window.location.href = `/screenplay/${screenplay.id}`;
  };

  const handleEdit = () => {
    window.location.href = `/editor/${screenplay.id}`;
  };

  return (
    <div className="screenplay-card">
      <h3 className="screenplay-title">{screenplay.title}</h3>
      <p className="screenplay-logline">{screenplay.logline}</p>
      <div className="screenplay-actions">
        <button onClick={handleView}>View</button>
        <button onClick={handleEdit}>Edit</button>
      </div>
    </div>
  );
};

export default ScreenplayCard;
