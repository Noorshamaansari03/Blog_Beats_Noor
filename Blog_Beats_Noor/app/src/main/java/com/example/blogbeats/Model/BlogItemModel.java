package com.example.blogbeats.Model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;



public class BlogItemModel implements Parcelable {
    private String heading;
    private String userName;
    private String date;
    private String post;
    private int likeCount;
    private String profileImage;
    private String postId; // Unique ID for each post
    private List<String> likedBy; // Stores user IDs who liked the post
    private boolean isSaved; // Whether the post is saved
    private String userId; // Added userId property

    // No-argument constructor for Firebase and frameworks requiring a default constructor
    public BlogItemModel() {
        this.heading = "";
        this.userName = "";
        this.date = "";
        this.post = "";
        this.likeCount = 0;
        this.profileImage = "";
        this.postId = "";
        this.likedBy = new ArrayList<>();
        this.isSaved = false;
        this.userId = "";
    }

    // Parameterized constructor
    public BlogItemModel(String heading, String userName, String date, String post, int likeCount, String profileImage, String userId) {
        this.heading = heading;
        this.userName = userName;
        this.date = date;
        this.post = post;
        this.likeCount = likeCount;
        this.postId = postId;
        this.profileImage = profileImage;
        this.userId = userId;
        this.likedBy = new ArrayList<>();
        this.isSaved = false;
    }

    // Getter and Setter Methods
    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        this.heading = heading;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getPost() {
        return post;
    }

    public void setPost(String post) {
        this.post = post;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public List<String> getLikedBy() {
        return likedBy;
    }

    public void setLikedBy(List<String> likedBy) {
        this.likedBy = likedBy;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "BlogItemModel{" +
                "heading='" + heading + '\'' +
                ", userName='" + userName + '\'' +
                ", date='" + date + '\'' +
                ", post='" + post + '\'' +
                ", likeCount=" + likeCount +
                ", profileImage='" + profileImage + '\'' +
                ", postId='" + postId + '\'' +
                ", likedBy=" + likedBy +
                ", isSaved=" + isSaved +
                ", userId='" + userId + '\'' +
                '}';
    }

    // Parcelable implementation remains unchanged
    protected BlogItemModel(Parcel in) {
        heading = in.readString();
        userName = in.readString();
        date = in.readString();
        post = in.readString();
        likeCount = in.readInt();
        profileImage = in.readString();
        postId = in.readString();
        likedBy = in.createStringArrayList();
        isSaved = in.readByte() != 0;
        userId = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(heading);
        dest.writeString(userName);
        dest.writeString(date);
        dest.writeString(post);
        dest.writeInt(likeCount);
        dest.writeString(profileImage);
        dest.writeString(postId);
        dest.writeStringList(likedBy);
        dest.writeByte((byte) (isSaved ? 1 : 0));
        dest.writeString(userId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<BlogItemModel> CREATOR = new Creator<BlogItemModel>() {
        @Override
        public BlogItemModel createFromParcel(Parcel in) {
            return new BlogItemModel(in);
        }

        @Override
        public BlogItemModel[] newArray(int size) {
            return new BlogItemModel[size];
        }
    };
}
