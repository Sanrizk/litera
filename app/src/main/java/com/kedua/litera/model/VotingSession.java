package com.kedua.litera.model;

import com.google.gson.annotations.SerializedName;

public class VotingSession {
    @SerializedName("id")
    private long id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("candidate_name")
    private String candidateName;

    @SerializedName("deadline")
    private String deadline;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("total_votes")
    private int totalVotes;

    @SerializedName("candidate_votes")
    private int candidateVotes;

    @SerializedName("has_voted")
    private boolean hasVoted;

    @SerializedName("user_vote")
    private String userVote; // "YES" or "NO"

    public VotingSession() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public int getTotalVotes() { return totalVotes; }
    public void setTotalVotes(int totalVotes) { this.totalVotes = totalVotes; }

    public int getCandidateVotes() { return candidateVotes; }
    public void setCandidateVotes(int candidateVotes) { this.candidateVotes = candidateVotes; }

    public boolean isHasVoted() { return hasVoted; }
    public void setHasVoted(boolean hasVoted) { this.hasVoted = hasVoted; }

    public String getUserVote() { return userVote; }
    public void setUserVote(String userVote) { this.userVote = userVote; }

    public int getApprovalPercentage() {
        if (totalVotes <= 0) return 0;
        return (int) (((float) candidateVotes / totalVotes) * 100);
    }
}
