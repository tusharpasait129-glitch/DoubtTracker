package doubttracker.service;

import doubttracker.model.Doubt;
import doubttracker.model.Doubt.Priority;
import doubttracker.model.Doubt.Status;
import doubttracker.util.FileHandler;

import java.util.*;
import java.util.stream.Collectors;

public class DoubtService {

    private List<Doubt> doubts;
    private int nextId;
    private final FileHandler fileHandler;

    public DoubtService() {
        this.fileHandler = new FileHandler();
        this.doubts = fileHandler.loadDoubts();
        this.nextId = doubts.isEmpty() ? 1 :
                doubts.stream().mapToInt(Doubt::getId).max().getAsInt() + 1;
    }

    public Doubt addDoubt(String subject, String topic, String questionText, Priority priority) {
        Doubt doubt = new Doubt(nextId++, subject, topic, questionText, priority);
        doubts.add(doubt);
        save();
        return doubt;
    }

    public boolean resolveDoubt(int id, String notes) {
        Optional<Doubt> opt = findById(id);
        if (opt.isPresent()) {
            Doubt d = opt.get();
            d.setStatus(Status.RESOLVED);
            if (notes != null && !notes.trim().isEmpty()) {
                d.setNotes(notes.trim());
            }
            save();
            return true;
        }
        return false;
    }

    public boolean deleteDoubt(int id) {
        boolean removed = doubts.removeIf(d -> d.getId() == id);
        if (removed) save();
        return removed;
    }

    public boolean updatePriority(int id, Priority priority) {
        Optional<Doubt> opt = findById(id);
        if (opt.isPresent()) {
            opt.get().setPriority(priority);
            save();
            return true;
        }
        return false;
    }

    public Optional<Doubt> findById(int id) {
        return doubts.stream().filter(d -> d.getId() == id).findFirst();
    }

    public List<Doubt> getAllDoubts() {
        return Collections.unmodifiableList(doubts);
    }

    public List<Doubt> getPendingDoubts() {
        return doubts.stream()
                .filter(d -> d.getStatus() == Status.PENDING)
                .collect(Collectors.toList());
    }

    public List<Doubt> getResolvedDoubts() {
        return doubts.stream()
                .filter(d -> d.getStatus() == Status.RESOLVED)
                .collect(Collectors.toList());
    }

    public List<Doubt> getDoubtsBySubject(String subject) {
        return doubts.stream()
                .filter(d -> d.getSubject().equalsIgnoreCase(subject))
                .collect(Collectors.toList());
    }

    public List<Doubt> getDoubtsByPriority(Priority priority) {
        return doubts.stream()
                .filter(d -> d.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Doubt> searchDoubts(String keyword) {
        String kw = keyword.toLowerCase();
        return doubts.stream()
                .filter(d ->
                        d.getQuestionText().toLowerCase().contains(kw) ||
                        d.getSubject().toLowerCase().contains(kw) ||
                        d.getTopic().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    public Map<String, long[]> getSummaryBySubject() {
        Map<String, long[]> summary = new LinkedHashMap<>();
        Set<String> subjects = doubts.stream()
                .map(Doubt::getSubject)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        for (String subject : subjects) {
            long total   = doubts.stream().filter(d -> d.getSubject().equalsIgnoreCase(subject)).count();
            long pending  = doubts.stream().filter(d -> d.getSubject().equalsIgnoreCase(subject) && d.getStatus() == Status.PENDING).count();
            long resolved = doubts.stream().filter(d -> d.getSubject().equalsIgnoreCase(subject) && d.getStatus() == Status.RESOLVED).count();
            summary.put(subject, new long[]{total, pending, resolved});
        }
        return summary;
    }

    public int getTotalCount()    { return doubts.size(); }
    public int getPendingCount()  { return (int) doubts.stream().filter(d -> d.getStatus() == Status.PENDING).count(); }
    public int getResolvedCount() { return (int) doubts.stream().filter(d -> d.getStatus() == Status.RESOLVED).count(); }

    private void save() {
        fileHandler.saveDoubts(doubts);
    }
}
