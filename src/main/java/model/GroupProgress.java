package model;

public class GroupProgress {

    private final int groupId;
    private final String groupName;
    private final int discoveredAnimals;
    private final int totalAnimals;

    public GroupProgress(
            int groupId,
            String groupName,
            int discoveredAnimals,
            int totalAnimals) {

        this.groupId = groupId;
        this.groupName = groupName;
        this.discoveredAnimals = discoveredAnimals;
        this.totalAnimals = totalAnimals;
    }

    public int getGroupId() {
        return groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public int getDiscoveredAnimals() {
        return discoveredAnimals;
    }

    public int getTotalAnimals() {
        return totalAnimals;
    }
}