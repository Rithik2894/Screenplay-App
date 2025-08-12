import React ,{useEffect,useState, useRef} from "react";
import axios from "axios";
import {useParams,useNavigate} from "react-router-dom";





	

function DropDown(props){
function DropDownitem(props){
	return (
	<a>classname="Drafts" {props.children}</a>
	)	
}
return(
	<div> classname="DropDown"{props.children}
	  <DropDownitem>
	         <select>
			 onChange={(e)=>{
				const c=allDrafts?.find((x)=>x.id ===e.target.value);
				console.log(c);
				
			 }}   
			 
    
			 {
				allDrafts ? allDrafts.map((draft)=> {
					
					return(
						<option key={draft.draftId} value={draft.draftId}>
						{draft.name}
						</option>
					);
				})
			:null }  
	               
	       </select>
	  </DropDownitem>
	</div>
)


}